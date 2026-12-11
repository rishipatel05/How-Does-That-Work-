package com.example.howdoesthatwork

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import com.example.howdoesthatwork.ui.theme.HowDoesThatWorkTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { PrototypeApp() }
    }
}

/**
 * Root composable and navigation state holder for the prototype.
 *
 * Built-in quiz history and the Gemini key are persisted in SharedPreferences. Generated guides
 * remain in memory for the current app session. Screen callbacks update the destination state so feature
 * composables stay independent from the prototype's string-based navigation implementation.
 */
@Composable
fun PrototypeApp() {
    val context = LocalContext.current
    val destination = rememberSaveable {
        mutableStateOf("home")
    }
    val quizReturnDestination = rememberSaveable {
        mutableStateOf("pc")
    }
    val quizScores = remember {
        mutableStateOf(loadPcQuizScores(context))
    }

    val fanQuizScores = remember {
        mutableStateOf(loadFanQuizScores(context))
    }

    val tvQuizScores = remember {
        mutableStateOf(loadTvQuizScores(context))
    }
    val geminiApiKey = remember {
        mutableStateOf(loadGeminiApiKey(context).ifBlank { BuildConfig.GEMINI_API_KEY })
    }
    val geminiClient = remember(geminiApiKey.value) { GeminiGuideClient(geminiApiKey.value) }
    val pendingAiQuery = rememberSaveable { mutableStateOf("") }
    val generatedGuide = remember { mutableStateOf<GeneratedGuide?>(null) }

    HowDoesThatWorkTheme(darkTheme = false, dynamicColor = false) {
        val showBottomBar = destination.value == "home" ||
            destination.value == "quizzes" ||
            destination.value == "apiKey"
        Scaffold(
            containerColor = Paper,
            modifier = Modifier.fillMaxSize(),
            bottomBar = {
                if (showBottomBar) {
                    PrototypeBottomBar(
                        currentDestination = destination.value,
                        onHome = { destination.value = "home" },
                        onQuizzes = { destination.value = "quizzes" },
                        onApiKey = { destination.value = "apiKey" },
                    )
                }
            },
        ) { padding ->
            when (destination.value) {
                "fan" -> FanDisassemblyScreen(
                    modifier = Modifier.padding(padding),
                    onBack = { destination.value = "home" },
                    onQuiz = {
                        quizReturnDestination.value = "fan"
                        destination.value = "fanQuiz"
                    },
                )
                "fanQuiz" -> FanQuizScreen(
                    modifier = Modifier.padding(padding),
                    onBack = { destination.value = quizReturnDestination.value },
                    onReviewFan = { destination.value = "fan" },
                    onHome = { destination.value = "home" },
                    onCompleted = { score ->
                        val updatedScores = (listOf(score) + fanQuizScores.value).take(10)
                        fanQuizScores.value = updatedScores
                        saveFanQuizScores(context, updatedScores)
                    },
                )
                "pc" -> PcDisassemblyScreen(
                    modifier = Modifier.padding(padding),
                    onBack = { destination.value = "home" },
                    onQuiz = {
                        quizReturnDestination.value = "pc"
                        destination.value = "pcQuiz"
                    },
                )
                "pcQuiz" -> PcQuizScreen(
                    modifier = Modifier.padding(padding),
                    onBack = { destination.value = quizReturnDestination.value },
                    onReviewPc = { destination.value = "pc" },
                    onHome = { destination.value = "home" },
                    onCompleted = { score ->
                        val updatedScores = (listOf(score) + quizScores.value).take(10)
                        quizScores.value = updatedScores
                        savePcQuizScores(context, updatedScores)
                    },
                )
                "tv" -> TvDisassemblyScreen(
                    modifier = Modifier.padding(padding),
                    onBack = { destination.value = "home" },
                    onQuiz = {
                        quizReturnDestination.value = "tv"
                        destination.value = "tvQuiz"
                    },
                )
                "tvQuiz" -> TvQuizScreen(
                    modifier = Modifier.padding(padding),
                    onBack = { destination.value = quizReturnDestination.value },
                    onReviewTv = { destination.value = "tv" },
                    onHome = { destination.value = "home" },
                    onCompleted = { score ->
                        val updatedScores = (listOf(score) + tvQuizScores.value).take(10)
                        tvQuizScores.value = updatedScores
                        saveTvQuizScores(context, updatedScores)
                    },
                )
                "apiKey" -> ApiKeyScreen(
                    savedKey = geminiApiKey.value,
                    modifier = Modifier.padding(padding),
                    onKeySaved = { key ->
                        geminiApiKey.value = key
                        saveGeminiApiKey(context, key)
                    },
                )
                "camera" -> AiCameraScreen(
                    modifier = Modifier.padding(padding),
                    client = geminiClient,
                    onBack = { destination.value = "home" },
                    onGuideReady = { guide ->
                        generatedGuide.value = guide
                        destination.value = "generatedGuide"
                    },
                )
                "aiSearch" -> AiSearchGenerationScreen(
                    query = pendingAiQuery.value,
                    client = geminiClient,
                    modifier = Modifier.padding(padding),
                    onBack = { destination.value = "home" },
                    onGuideReady = { guide ->
                        generatedGuide.value = guide
                        destination.value = "generatedGuide"
                    },
                )
                "generatedGuide" -> generatedGuide.value?.let { guide ->
                    GeneratedDisassemblyScreen(
                        guide = guide,
                        modifier = Modifier.padding(padding),
                        onBack = { destination.value = "home" },
                        onQuiz = { destination.value = "generatedQuiz" },
                    )
                } ?: run { destination.value = "home" }
                "generatedQuiz" -> generatedGuide.value?.let { guide ->
                    GeneratedQuizScreen(
                        guide = guide,
                        modifier = Modifier.padding(padding),
                        onBack = { destination.value = "generatedGuide" },
                        onHome = { destination.value = "home" },
                    )
                } ?: run { destination.value = "home" }
                "quizzes" -> QuizHistoryScreen(
                    scores = quizScores.value,
                    fanScores = fanQuizScores.value,
                    tvScores = tvQuizScores.value,
                    onTakeFanQuiz = {
                        quizReturnDestination.value = "quizzes"
                        destination.value = "fanQuiz"
                    },
                    modifier = Modifier.padding(padding),
                    onTakePcQuiz = {
                        quizReturnDestination.value = "quizzes"
                        destination.value = "pcQuiz"
                    },
                    onTakeTvQuiz = {
                        quizReturnDestination.value = "quizzes"
                        destination.value = "tvQuiz"
                    },
                )
                else -> HomeScreen(
                    modifier = Modifier.padding(padding),
                    onSearch = { query: String ->
                        when (query.trim().lowercase()) {
                            "cooling fan", "fan" -> destination.value = "fan"
                            "desktop pc", "pc", "computer" -> destination.value = "pc"
                            "smart tv", "tv", "television" -> destination.value = "tv"
                            else -> {
                                pendingAiQuery.value = query.trim()
                                destination.value = "aiSearch"
                            }
                        }
                    },
                    onCamera = { destination.value = "camera" },
                    onObject = { destination.value = "fan" },
                    onPc = { destination.value = "pc" },
                    onTv = { destination.value = "tv" },
                )
            }
        }
    }
}

private const val GEMINI_PREFERENCES = "gemini_settings"
private const val GEMINI_API_KEY_PREFERENCE = "api_key"

private fun loadGeminiApiKey(context: Context): String =
    context.getSharedPreferences(GEMINI_PREFERENCES, Context.MODE_PRIVATE)
        .getString(GEMINI_API_KEY_PREFERENCE, "")
        .orEmpty()

private fun saveGeminiApiKey(context: Context, key: String) {
    context.getSharedPreferences(GEMINI_PREFERENCES, Context.MODE_PRIVATE)
        .edit()
        .putString(GEMINI_API_KEY_PREFERENCE, key)
        .apply()
}

private const val QUIZ_PREFERENCES = "quiz_history"
private const val PC_QUIZ_SCORES = "pc_scores"

private fun loadPcQuizScores(context: Context): List<Int> =
    context.getSharedPreferences(QUIZ_PREFERENCES, Context.MODE_PRIVATE)
        .getString(PC_QUIZ_SCORES, "")
        .orEmpty()
        .split(",")
        .mapNotNull(String::toIntOrNull)

private fun savePcQuizScores(context: Context, scores: List<Int>) {
    context.getSharedPreferences(QUIZ_PREFERENCES, Context.MODE_PRIVATE)
        .edit()
        .putString(PC_QUIZ_SCORES, scores.joinToString(","))
        .apply()
}

private const val FAN_QUIZ_SCORES = "fan_scores"

private fun loadFanQuizScores(context: Context): List<Int> =
    context.getSharedPreferences(QUIZ_PREFERENCES, Context.MODE_PRIVATE)
        .getString(FAN_QUIZ_SCORES, "")
        .orEmpty()
        .split(",")
        .mapNotNull(String::toIntOrNull)

private fun saveFanQuizScores(context: Context, scores: List<Int>) {
    context.getSharedPreferences(QUIZ_PREFERENCES, Context.MODE_PRIVATE)
        .edit()
        .putString(FAN_QUIZ_SCORES, scores.joinToString(","))
        .apply()
}

private const val TV_QUIZ_SCORES = "tv_scores"

private fun loadTvQuizScores(context: Context): List<Int> =
    context.getSharedPreferences(QUIZ_PREFERENCES, Context.MODE_PRIVATE)
        .getString(TV_QUIZ_SCORES, "")
        .orEmpty()
        .split(",")
        .mapNotNull(String::toIntOrNull)

private fun saveTvQuizScores(context: Context, scores: List<Int>) {
    context.getSharedPreferences(QUIZ_PREFERENCES, Context.MODE_PRIVATE)
        .edit()
        .putString(TV_QUIZ_SCORES, scores.joinToString(","))
        .apply()
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun AppPreview() { PrototypeApp() }
