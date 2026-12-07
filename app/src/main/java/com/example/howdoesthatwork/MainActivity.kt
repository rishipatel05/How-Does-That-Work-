package com.example.howdoesthatwork

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.howdoesthatwork.ui.theme.HowDoesThatWorkTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { PrototypeApp() }
    }
}

@Composable
fun PrototypeApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val destination = androidx.compose.runtime.saveable.rememberSaveable {
        androidx.compose.runtime.mutableStateOf("home")
    }
    val quizReturnDestination = androidx.compose.runtime.saveable.rememberSaveable {
        androidx.compose.runtime.mutableStateOf("pc")
    }
    val quizScores = androidx.compose.runtime.remember {
        androidx.compose.runtime.mutableStateOf(loadPcQuizScores(context))
    }

    HowDoesThatWorkTheme(darkTheme = false, dynamicColor = false) {
        val showBottomBar = destination.value == "home" || destination.value == "quizzes"
        Scaffold(
            containerColor = Paper,
            modifier = Modifier.fillMaxSize(),
            bottomBar = {
                if (showBottomBar) {
                    PrototypeBottomBar(
                        currentDestination = destination.value,
                        onHome = { destination.value = "home" },
                        onQuizzes = { destination.value = "quizzes" },
                    )
                }
            },
        ) { padding ->
            when (destination.value) {
                "fan" -> FanDisassemblyScreen(
                    modifier = Modifier.padding(padding),
                    onBack = { destination.value = "home" },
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
                "quizzes" -> QuizHistoryScreen(
                    scores = quizScores.value,
                    modifier = Modifier.padding(padding),
                    onTakePcQuiz = {
                        quizReturnDestination.value = "quizzes"
                        destination.value = "pcQuiz"
                    },
                )
                "tv" -> TvDisassemblyScreen(
                    modifier = Modifier.padding(padding),
                    onBack = { destination.value = "home" },
                )
                else -> HomeScreen(
                    modifier = Modifier.padding(padding),
                    onObject = { destination.value = "fan" },
                    onPc = { destination.value = "pc" },
                    onTv = { destination.value = "tv" },
                )
            }
        }
    }
}

private const val QUIZ_PREFERENCES = "quiz_history"
private const val PC_QUIZ_SCORES = "pc_scores"

private fun loadPcQuizScores(context: android.content.Context): List<Int> =
    context.getSharedPreferences(QUIZ_PREFERENCES, android.content.Context.MODE_PRIVATE)
        .getString(PC_QUIZ_SCORES, "")
        .orEmpty()
        .split(",")
        .mapNotNull(String::toIntOrNull)

private fun savePcQuizScores(context: android.content.Context, scores: List<Int>) {
    context.getSharedPreferences(QUIZ_PREFERENCES, android.content.Context.MODE_PRIVATE)
        .edit()
        .putString(PC_QUIZ_SCORES, scores.joinToString(","))
        .apply()
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun AppPreview() { PrototypeApp() }
