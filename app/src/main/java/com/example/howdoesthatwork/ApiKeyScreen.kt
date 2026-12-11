package com.example.howdoesthatwork

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

/**
 * Development settings screen for validating and saving a Gemini Developer API key.
 *
 * The caller owns persistence through [onKeySaved]. Keys are stored locally for this prototype;
 * production builds should use a protected backend or Firebase AI Logic with App Check.
 */
@Composable
fun ApiKeyScreen(
    savedKey: String,
    modifier: Modifier = Modifier,
    onKeySaved: (String) -> Unit,
) {
    var draftKey by remember(savedKey) { mutableStateOf(savedKey) }
    var showKey by remember { mutableStateOf(false) }
    var testing by remember { mutableStateOf(false) }
    var resultMessage by remember { mutableStateOf<String?>(null) }
    var success by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Column(
        modifier.fillMaxSize().background(Paper).verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            "API KEY",
            color = Green,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp,
        )
        Text(
            "Connect Gemini",
            color = Ink,
            fontFamily = FontFamily.Serif,
            fontSize = 34.sp,
            lineHeight = 38.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            "Enter a Gemini Developer API key to enable object recognition, generated disassembly guides, quizzes, and open-ended search.",
            color = Muted,
            fontSize = 15.sp,
            lineHeight = 21.sp,
        )

        Column(
            Modifier.fillMaxWidth().background(Mint, RoundedCornerShape(12.dp)).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("Local prototype storage", color = DarkGreen, fontWeight = FontWeight.Bold)
            Text(
                "The key is stored on this device in app preferences. This is convenient for development, but an API key inside a distributed app can be extracted. Use Firebase AI Logic with App Check before production.",
                color = Ink,
                fontSize = 13.sp,
                lineHeight = 18.sp,
            )
        }

        OutlinedTextField(
            value = draftKey,
            onValueChange = {
                draftKey = it.trim()
                resultMessage = null
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Gemini API key") },
            placeholder = { Text("AIza…") },
            singleLine = true,
            visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            trailingIcon = {
                TextButton(onClick = { showKey = !showKey }) {
                    Text(if (showKey) "Hide" else "Show", color = Green)
                }
            },
        )

        Button(
            onClick = {
                testing = true
                resultMessage = null
                scope.launch {
                    GeminiGuideClient(draftKey).validateApiKey()
                        .onSuccess {
                            onKeySaved(draftKey)
                            success = true
                            resultMessage = "Connected successfully. Gemini features are ready."
                        }
                        .onFailure {
                            success = false
                            resultMessage = it.message ?: "This key could not connect to Gemini."
                        }
                    testing = false
                }
            },
            enabled = draftKey.isNotBlank() && !testing,
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
            shape = RoundedCornerShape(6.dp),
            colors = ButtonDefaults.buttonColors(containerColor = DarkGreen),
        ) {
            if (testing) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = androidx.compose.ui.graphics.Color.White,
                    strokeWidth = 2.dp,
                )
                Spacer(Modifier.width(10.dp))
                Text("Testing Gemini…", fontWeight = FontWeight.Bold)
            } else {
                Text("Save and test key", fontWeight = FontWeight.Bold)
            }
        }

        resultMessage?.let { message ->
            Row(
                Modifier.fillMaxWidth()
                    .background(if (success) Mint else Pink, RoundedCornerShape(9.dp))
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    if (success) "✓" else "!",
                    color = if (success) DarkGreen else Red,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    message,
                    modifier = Modifier.weight(1f),
                    color = if (success) DarkGreen else Red,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                )
            }
        }

        if (savedKey.isNotBlank()) {
            OutlinedButton(
                onClick = {
                    draftKey = ""
                    onKeySaved("")
                    success = false
                    resultMessage = "Saved API key removed from this device."
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
                shape = RoundedCornerShape(6.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Red),
            ) {
                Text("Remove saved key", fontWeight = FontWeight.Bold)
            }
        }

        Text(
            "You can create a Gemini Developer API key in Google AI Studio.",
            modifier = Modifier.fillMaxWidth(),
            color = Muted,
            fontSize = 12.sp,
            lineHeight = 17.sp,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(12.dp))
    }
}
