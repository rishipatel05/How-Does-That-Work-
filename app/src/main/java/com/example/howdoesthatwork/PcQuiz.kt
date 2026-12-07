package com.example.howdoesthatwork

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class PcQuizQuestion(
    val part: PcPart,
    val prompt: String,
    val answers: List<String>,
    val correctAnswer: String,
    val explanation: String,
)

private val pcQuizQuestions = listOf(
    PcQuizQuestion(
        PcPart.CPU,
        "Which component follows instructions and coordinates the computer’s work?",
        listOf("Processor (CPU)", "Power Supply", "Solid-state Drive"),
        "Processor (CPU)",
        "The CPU fetches instructions, performs calculations, and coordinates the other components.",
    ),
    PcQuizQuestion(
        PcPart.RAM,
        "Where does a computer keep information that programs need right now?",
        listOf("Graphics Card", "Memory (RAM)", "Power Supply"),
        "Memory (RAM)",
        "RAM is fast, temporary workspace for active programs and their data.",
    ),
    PcQuizQuestion(
        PcPart.STORAGE,
        "Which part keeps files even after the computer is turned off?",
        listOf("Processor (CPU)", "Memory (RAM)", "Solid-state Drive"),
        "Solid-state Drive",
        "An SSD uses non-volatile flash memory, so its contents remain without power.",
    ),
    PcQuizQuestion(
        PcPart.GPU,
        "Which component specializes in producing the pictures shown on the display?",
        listOf("Graphics Card", "Solid-state Drive", "Memory (RAM)"),
        "Graphics Card",
        "The GPU performs many visual calculations at once and turns data into images.",
    ),
    PcQuizQuestion(
        PcPart.POWER,
        "Which component converts wall electricity into safe voltages for the PC?",
        listOf("Power Supply", "Graphics Card", "Processor (CPU)"),
        "Power Supply",
        "The PSU converts and distributes steady power to the motherboard and connected parts.",
    ),
)

@Composable
fun PcQuizScreen(
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    onReviewPc: () -> Unit,
    onHome: () -> Unit,
    onCompleted: (Int) -> Unit,
) {
    var questionIndex by rememberSaveable { mutableIntStateOf(0) }
    var selectedAnswer by rememberSaveable { mutableStateOf<String?>(null) }
    var score by rememberSaveable { mutableIntStateOf(0) }
    var finished by rememberSaveable { mutableStateOf(false) }

    fun restartQuiz() {
        questionIndex = 0
        selectedAnswer = null
        score = 0
        finished = false
    }

    Column(modifier.fillMaxSize().background(Paper)) {
        PcQuizHeader(
            title = if (finished) "QUIZ RESULTS" else "PC KNOWLEDGE QUIZ",
            progress = if (finished) "$score / ${pcQuizQuestions.size}" else "${questionIndex + 1} / ${pcQuizQuestions.size}",
            onBack = onBack,
        )
        BoxWithConstraints(Modifier.fillMaxWidth().weight(1f)) {
            val compactSpacing = maxHeight < 850.dp || maxWidth < 380.dp
            if (finished) {
                PcQuizResults(
                    score = score,
                    total = pcQuizQuestions.size,
                    onRetry = ::restartQuiz,
                    onReview = onReviewPc,
                    onHome = onHome,
                )
            } else {
                val question = pcQuizQuestions[questionIndex]
                PcQuestionContent(
                    compactSpacing = compactSpacing,
                question = question,
                questionNumber = questionIndex + 1,
                totalQuestions = pcQuizQuestions.size,
                selectedAnswer = selectedAnswer,
                onAnswer = { answer ->
                    if (selectedAnswer == null) {
                        selectedAnswer = answer
                        if (answer == question.correctAnswer) score++
                    }
                },
                onNext = {
                    if (questionIndex == pcQuizQuestions.lastIndex) {
                        finished = true
                        onCompleted(score)
                    } else {
                        questionIndex++
                        selectedAnswer = null
                    }
                },
                )
            }
        }
    }
}

@Composable
private fun PcQuizHeader(
    title: String,
    progress: String,
    onBack: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TextButton(
            onClick = onBack,
            modifier = Modifier.width(48.dp),
            contentPadding = PaddingValues(0.dp),
        ) {
            Text("←", color = Ink, fontSize = 24.sp)
        }
        Text(
            title,
            modifier = Modifier.weight(1f),
            color = Ink,
            fontSize = 10.sp,
            letterSpacing = 1.4.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Text(
            progress,
            color = DarkGreen,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.background(Mint, RoundedCornerShape(40.dp))
                .padding(horizontal = 10.dp, vertical = 7.dp),
        )
    }
    HorizontalDivider(color = Line)
}

@Composable
private fun PcQuestionContent(
    question: PcQuizQuestion,
    questionNumber: Int,
    totalQuestions: Int,
    selectedAnswer: String?,
    compactSpacing: Boolean,
    onAnswer: (String) -> Unit,
    onNext: () -> Unit,
) {
    val answered = selectedAnswer != null
    val isCorrect = selectedAnswer == question.correctAnswer

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(
                horizontal = if (compactSpacing) 20.dp else 24.dp,
                vertical = if (compactSpacing) 14.dp else 20.dp,
            ),
        verticalArrangement = Arrangement.spacedBy(if (compactSpacing) 11.dp else 16.dp),
    ) {
        LinearProgressIndicator(
            progress = { questionNumber.toFloat() / totalQuestions },
            modifier = Modifier.fillMaxWidth().height(6.dp),
            color = Green,
            trackColor = Line,
        )
        Text(
            "QUESTION $questionNumber",
            color = Green,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp,
        )
        Box(
            Modifier.fillMaxWidth().height(if (compactSpacing) 105.dp else 145.dp)
                .background(question.part.accent.copy(alpha = .10f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center,
        ) {
            PcIllustration(
                modifier = Modifier.fillMaxWidth()
                    .height(if (compactSpacing) 98.dp else 135.dp)
                    .padding(6.dp),
                visibleParts = setOf(question.part),
                highlighted = question.part,
                compact = true,
            )
        }
        Text(
            question.prompt,
            color = Ink,
            fontFamily = FontFamily.Serif,
            fontSize = if (compactSpacing) 23.sp else 27.sp,
            lineHeight = if (compactSpacing) 28.sp else 32.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            "Choose one answer",
            color = Muted,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
        )

        question.answers.forEachIndexed { index, answer ->
            val isSelected = selectedAnswer == answer
            val isAnswerCorrect = answer == question.correctAnswer
            val borderColor = when {
                answered && isAnswerCorrect -> Green
                answered && isSelected -> Red
                else -> Line
            }
            val backgroundColor = when {
                answered && isAnswerCorrect -> Mint
                answered && isSelected -> Pink
                else -> Color.White
            }
            Row(
                Modifier.fillMaxWidth().heightIn(min = if (compactSpacing) 52.dp else 58.dp)
                    .background(backgroundColor, RoundedCornerShape(8.dp))
                    .border(1.dp, borderColor, RoundedCornerShape(8.dp))
                    .clickable(enabled = !answered) { onAnswer(answer) }
                    .padding(
                        horizontal = if (compactSpacing) 14.dp else 16.dp,
                        vertical = if (compactSpacing) 9.dp else 12.dp,
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    ('A'.code + index).toChar().toString(),
                    color = if (answered && isAnswerCorrect) Green else Muted,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.background(Paper, RoundedCornerShape(50))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                )
                Text(
                    answer,
                    modifier = Modifier.weight(1f),
                    color = Ink,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                )
                if (answered && isAnswerCorrect) Text("✓", color = Green, fontWeight = FontWeight.Bold)
                else if (answered && isSelected) Text("×", color = Red, fontWeight = FontWeight.Bold)
            }
        }

        if (answered) {
            Column(
                Modifier.fillMaxWidth()
                    .background(if (isCorrect) Mint else Pink, RoundedCornerShape(8.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    if (isCorrect) "Correct!" else "Not quite",
                    color = if (isCorrect) DarkGreen else Red,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                )
                Text(question.explanation, color = Ink, fontSize = 14.sp, lineHeight = 20.sp)
            }
            Button(
                onClick = onNext,
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                shape = RoundedCornerShape(5.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DarkGreen),
            ) {
                Text(
                    if (questionNumber == totalQuestions) "See my results" else "Next question  →",
                    fontWeight = FontWeight.Bold,
                )
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun PcQuizResults(
    score: Int,
    total: Int,
    onRetry: () -> Unit,
    onReview: () -> Unit,
    onHome: () -> Unit,
) {
    val percentage = score.toFloat() / total
    val message = when {
        percentage == 1f -> "PC expert!"
        percentage >= .6f -> "Great work!"
        else -> "Keep exploring!"
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(
            Modifier.size(150.dp).background(Mint, RoundedCornerShape(75.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("$score/$total", color = DarkGreen, fontSize = 38.sp, fontWeight = FontWeight.Bold)
                Text("CORRECT", color = Green, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            }
        }
        Text(
            message,
            color = Ink,
            fontFamily = FontFamily.Serif,
            fontSize = 34.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Text(
            if (score == total) "You know what every major PC component does."
            else "You answered $score of $total correctly. Review the PC and try again whenever you’re ready.",
            color = Muted,
            fontSize = 15.sp,
            lineHeight = 21.sp,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(4.dp))
        Button(
            onClick = onRetry,
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
            shape = RoundedCornerShape(5.dp),
            colors = ButtonDefaults.buttonColors(containerColor = DarkGreen),
        ) {
            Text("Try quiz again", fontWeight = FontWeight.Bold)
        }
        OutlinedButton(
            onClick = onReview,
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
            shape = RoundedCornerShape(5.dp),
            border = BorderStroke(1.dp, DarkGreen),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = DarkGreen),
        ) {
            Text("Review PC parts", fontWeight = FontWeight.Bold)
        }
        TextButton(
            onClick = onHome,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        ) {
            Text("Return to home", color = Green, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(16.dp))
    }
}
