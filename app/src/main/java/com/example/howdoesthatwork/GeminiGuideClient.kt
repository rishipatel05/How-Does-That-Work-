package com.example.howdoesthatwork

import android.graphics.Bitmap
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL

/** A physical component returned for a generated disassembly guide. */
data class GeneratedPart(val name: String, val role: String, val description: String)

/** A multiple-choice question associated with one generated object part. */
data class GeneratedQuestion(
    val prompt: String,
    val options: List<String>,
    val answerIndex: Int,
    val explanation: String,
)

/**
 * Complete AI-generated learning content shared by the disassembly and quiz screens.
 *
 * [questions] is normalized during parsing so it contains one entry for every [parts] entry.
 */
data class GeneratedGuide(
    val objectName: String,
    val category: String,
    val summary: String,
    val confidence: Int,
    val parts: List<GeneratedPart>,
    val questions: List<GeneratedQuestion>,
)

/**
 * Small REST client for Gemini object identification and guide generation.
 *
 * The client accepts either the key saved by the API Key screen or the build-time fallback.
 * It keeps networking off the main thread, converts model output into [GeneratedGuide], and
 * supplies fallback questions when Gemini omits a question for a generated part.
 */
class GeminiGuideClient(private val apiKey: String = BuildConfig.GEMINI_API_KEY) {
    val isConfigured: Boolean get() = apiKey.isNotBlank()

    suspend fun validateApiKey(): Result<Unit> = withContext(Dispatchers.IO) {
        if (!isConfigured) {
            return@withContext Result.failure(IllegalArgumentException("Enter a Gemini API key first."))
        }
        runCatching {
            val connection = URL(
                "https://generativelanguage.googleapis.com/v1beta/models/$MODEL?key=$apiKey"
            ).openConnection() as HttpURLConnection
            try {
                connection.requestMethod = "GET"
                connection.connectTimeout = 15_000
                connection.readTimeout = 20_000
                if (connection.responseCode !in 200..299) {
                    val error = connection.errorStream?.bufferedReader()?.use { it.readText() }
                    throw IllegalStateException(
                        when (connection.responseCode) {
                            400, 401, 403 -> "Gemini rejected this key. Check that it is correct and enabled."
                            else -> "Gemini test failed (${connection.responseCode}): ${error.orEmpty()}"
                        }
                    )
                }
            } finally {
                connection.disconnect()
            }
        }
    }

    suspend fun identifyAndGenerate(bitmap: Bitmap): Result<GeneratedGuide> =
        requestGuide(IMAGE_PROMPT, bitmap)

    suspend fun generateForQuery(query: String): Result<GeneratedGuide> =
        requestGuide(TEXT_PROMPT.replace("{{QUERY}}", query.trim()), null)

    suspend fun regenerateForCorrection(name: String, bitmap: Bitmap?): Result<GeneratedGuide> =
        requestGuide(TEXT_PROMPT.replace("{{QUERY}}", name.trim()), bitmap)

    private suspend fun requestGuide(prompt: String, bitmap: Bitmap?): Result<GeneratedGuide> =
        withContext(Dispatchers.IO) {
            if (!isConfigured) {
                return@withContext Result.failure(
                    IllegalStateException("Add GEMINI_API_KEY to local.properties, then rebuild the app.")
                )
            }
            runCatching {
                val requestParts = JSONArray().put(JSONObject().put("text", prompt))
                bitmap?.let {
                    val stream = ByteArrayOutputStream()
                    it.compress(Bitmap.CompressFormat.JPEG, 82, stream)
                    requestParts.put(
                        JSONObject().put(
                            "inline_data",
                            JSONObject()
                                .put("mime_type", "image/jpeg")
                                .put("data", Base64.encodeToString(stream.toByteArray(), Base64.NO_WRAP)),
                        )
                    )
                }
                val body = JSONObject()
                    .put("contents", JSONArray().put(JSONObject().put("parts", requestParts)))
                    .put(
                        "generationConfig",
                        JSONObject()
                            .put("responseMimeType", "application/json")
                            .put("maxOutputTokens", 8_192),
                    )

                val connection = URL(
                    "https://generativelanguage.googleapis.com/v1beta/models/$MODEL:generateContent?key=$apiKey"
                ).openConnection() as HttpURLConnection
                try {
                    connection.requestMethod = "POST"
                    connection.connectTimeout = 20_000
                    connection.readTimeout = 90_000
                    connection.doOutput = true
                    connection.setRequestProperty("Content-Type", "application/json")
                    connection.outputStream.use { it.write(body.toString().toByteArray()) }

                    val responseText = if (connection.responseCode in 200..299) {
                        connection.inputStream.bufferedReader().use { it.readText() }
                    } else {
                        val error = connection.errorStream?.bufferedReader()?.use { it.readText() }
                        throw IllegalStateException(
                            readableApiError(connection.responseCode, error)
                        )
                    }
                    val response = JSONObject(responseText)
                    val candidates = response.optJSONArray("candidates")
                        ?: throw IllegalStateException("Gemini returned no generated result.")
                    if (candidates.length() == 0) {
                        throw IllegalStateException(
                            response.optJSONObject("promptFeedback")
                                ?.optString("blockReason")
                                ?.takeIf { it.isNotBlank() }
                                ?.let { "Gemini blocked this request: $it." }
                                ?: "Gemini returned no generated result."
                        )
                    }
                    val responseParts = candidates.getJSONObject(0)
                        .getJSONObject("content")
                        .getJSONArray("parts")
                    val combinedText = buildString {
                        for (index in 0 until responseParts.length()) {
                            val text = responseParts.getJSONObject(index).optString("text")
                            if (text.isNotBlank()) append(text)
                        }
                    }
                    val jsonText = extractJsonObject(combinedText)
                    parseGuide(JSONObject(jsonText))
                } finally {
                    connection.disconnect()
                }
            }
        }

    private fun extractJsonObject(text: String): String {
        val cleaned = text
            .replace("```json", "")
            .replace("```", "")
            .trim()
        val start = cleaned.indexOf('{')
        val end = cleaned.lastIndexOf('}')
        require(start >= 0 && end > start) {
            "Gemini returned an incomplete guide. Please try again."
        }
        return cleaned.substring(start, end + 1)
    }

    private fun readableApiError(code: Int, errorBody: String?): String {
        val apiMessage = runCatching {
            JSONObject(errorBody.orEmpty())
                .optJSONObject("error")
                ?.optString("message")
                ?.takeIf { it.isNotBlank() }
        }.getOrNull()
        return when (code) {
            400 -> apiMessage ?: "Gemini could not understand the request."
            401, 403 -> "Gemini rejected the API key. Test or replace it in the API Key tab."
            404 -> "The configured Gemini model is unavailable for this API key."
            429 -> "Gemini\'s usage limit has been reached. Wait a moment or check the key\'s quota."
            in 500..599 -> "Gemini is temporarily unavailable. Please try again."
            else -> apiMessage ?: "Gemini request failed (HTTP $code)."
        }
    }

    private fun parseGuide(json: JSONObject): GeneratedGuide {
        val partsJson = json.getJSONArray("parts")
        val parts = buildList {
            for (index in 0 until partsJson.length()) {
                val item = partsJson.getJSONObject(index)
                add(
                    GeneratedPart(
                        item.getString("name"),
                        item.getString("role"),
                        item.getString("description"),
                    )
                )
            }
        }.take(8)

        val questionsJson = json.getJSONArray("questions")
        val generatedQuestions = buildList {
            for (index in 0 until questionsJson.length()) {
                val item = questionsJson.getJSONObject(index)
                val optionsJson = item.getJSONArray("options")
                val options = buildList {
                    for (optionIndex in 0 until optionsJson.length()) add(optionsJson.getString(optionIndex))
                }
                add(
                    GeneratedQuestion(
                        item.getString("prompt"),
                        options,
                        if (options.isEmpty()) 0 else item.getInt("answerIndex").coerceIn(options.indices),
                        item.getString("explanation"),
                    )
                )
            }
        }

        require(parts.size >= 3) { "Gemini returned too few parts." }
        val questions = parts.mapIndexed { index, part ->
            generatedQuestions.getOrNull(index)?.takeIf { it.options.size >= 2 }
                ?: fallbackQuestion(part, parts)
        }
        return GeneratedGuide(
            objectName = json.getString("objectName"),
            category = json.optString("category", "Everyday object"),
            summary = json.getString("summary"),
            confidence = json.optInt("confidence", 80).coerceIn(0, 100),
            parts = parts,
            questions = questions,
        )
    }

    private fun fallbackQuestion(
        part: GeneratedPart,
        allParts: List<GeneratedPart>,
    ): GeneratedQuestion {
        val distractors = allParts.asSequence()
            .filterNot { it.name == part.name }
            .map { it.role }
            .distinct()
            .take(2)
            .toList()
        val options = (listOf(part.role) + distractors + listOf("It has no role"))
            .distinct()
            .take(3)
        return GeneratedQuestion(
            prompt = "What does ${part.name} do in this object?",
            options = options,
            answerIndex = 0,
            explanation = part.description,
        )
    }

    private companion object {
        const val MODEL = "gemini-3.8-flash"
        const val JSON_SHAPE = """
Return only JSON with exactly this shape:
{"objectName":"common object name","category":"short category","summary":"two sentence explanation","confidence":80,"parts":[{"name":"part name","role":"short role","description":"one or two educational sentences"}],"questions":[{"prompt":"question about the parts","options":["answer","distractor","distractor"],"answerIndex":0,"explanation":"brief teaching explanation"}]}
Create 4 to 7 physically meaningful parts. Create exactly one quiz question for every part, in the same order as the parts array. Each question must test the role of its matching part. Keep language suitable for curious learners. Never include dangerous instructions, repair steps, or instructions to open mains-powered or hazardous equipment.
"""
        const val IMAGE_PROMPT = """
Identify the primary everyday object in this photo. If uncertain, choose the most likely specific object and express uncertainty through confidence. Then create an educational virtual disassembly guide and quiz.
$JSON_SHAPE
"""
        const val TEXT_PROMPT = """
Create an educational virtual disassembly guide for this search: "{{QUERY}}".
If the request is not a physical object that can be meaningfully explained through parts, choose the closest safe physical object and name it clearly.
$JSON_SHAPE
"""
    }
}
