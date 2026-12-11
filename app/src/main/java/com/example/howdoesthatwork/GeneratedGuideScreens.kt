package com.example.howdoesthatwork

import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Interactive exploded schematic for a Gemini-generated guide.
 *
 * Parts remain in stable diagram positions while visible and disappear as the learner removes
 * them. The quiz becomes available only after every generated part has been explored.
 */
@Composable
fun GeneratedDisassemblyScreen(
    guide: GeneratedGuide,
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    onQuiz: () -> Unit,
) {
    var remainingNames by remember(guide) { mutableStateOf(guide.parts.map { it.name }.toSet()) }
    var selectedName by rememberSaveable(guide.objectName) { mutableStateOf<String?>(null) }
    val selected = guide.parts.firstOrNull { it.name == selectedName }
    val removed = guide.parts.size - remainingNames.size

    Column(modifier.fillMaxSize().background(Paper).verticalScroll(rememberScrollState())) {
        GeneratedHeader(
            title = guide.objectName.uppercase(),
            progress = "$removed / ${guide.parts.size}",
            onBack = onBack,
        )
        Column(
            Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("GEMINI-GENERATED GUIDE", color = Green, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.8.sp)
            Text(
                if (remainingNames.isEmpty()) "Disassembled!" else "What’s inside a ${guide.objectName}?",
                color = Ink,
                fontFamily = FontFamily.Serif,
                fontSize = 31.sp,
                lineHeight = 35.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(guide.summary, color = Muted, fontSize = 14.sp, lineHeight = 20.sp)
            Text(
                "AI-generated content can make mistakes. Do not physically open hazardous or mains-powered objects.",
                color = Red,
                fontSize = 11.sp,
                lineHeight = 15.sp,
            )
        }

        GeneratedObjectDiagram(
            guide = guide,
            remainingNames = remainingNames,
            selectedName = selectedName,
            onPartClick = { selectedName = it.name },
        )

        Column(
            Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (remainingNames.isEmpty()) {
                Text(
                    "You explored all ${guide.parts.size} parts.",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    color = Ink,
                    fontWeight = FontWeight.Bold,
                )
                Button(
                    onClick = onQuiz,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DarkGreen),
                ) {
                    Text("Take the generated quiz  →", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = {
                        remainingNames = guide.parts.map { it.name }.toSet()
                        selectedName = null
                    },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
                ) {
                    Text("Reassemble", color = DarkGreen, fontWeight = FontWeight.Bold)
                }
            } else if (selected != null) {
                Text(selected.role.uppercase(), color = Green, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Text(selected.name, color = Ink, fontFamily = FontFamily.Serif, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                Text(selected.description, color = Muted, fontSize = 14.sp, lineHeight = 20.sp)
                Button(
                    onClick = {
                        remainingNames = remainingNames - selected.name
                        selectedName = null
                    },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DarkGreen),
                ) {
                    Text("Remove ${selected.name.lowercase()}  ›", fontWeight = FontWeight.Bold)
                }
            } else {
                Text("Tap a visible part to learn what it does.", color = DarkGreen, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun GeneratedObjectDiagram(
    guide: GeneratedGuide,
    remainingNames: Set<String>,
    selectedName: String?,
    onPartClick: (GeneratedPart) -> Unit,
) {
    val leftParts = guide.parts.filterIndexed { index, _ -> index % 2 == 0 }
    val rightParts = guide.parts.filterIndexed { index, _ -> index % 2 == 1 }
    val rows = maxOf(leftParts.size, rightParts.size)
    val diagramHeight = (rows * 74 + 34).dp

    Box(
        Modifier.fillMaxWidth().height(diagramHeight).background(Stage).padding(12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.matchParentSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val leftCount = leftParts.size.coerceAtLeast(1)
            val rightCount = rightParts.size.coerceAtLeast(1)
            leftParts.forEachIndexed { index, _ ->
                val y = size.height * (index + 1f) / (leftCount + 1f)
                drawLine(Line, center, Offset(size.width * .28f, y), strokeWidth = 3f)
            }
            rightParts.forEachIndexed { index, _ ->
                val y = size.height * (index + 1f) / (rightCount + 1f)
                drawLine(Line, center, Offset(size.width * .72f, y), strokeWidth = 3f)
            }
            drawCircle(Mint, radius = 58f, center = center)
            drawCircle(Green, radius = 58f, center = center, style = Stroke(4f))
        }

        Row(
            Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            DiagramPartColumn(
                parts = leftParts,
                allParts = guide.parts,
                remainingNames = remainingNames,
                selectedName = selectedName,
                onPartClick = onPartClick,
                modifier = Modifier.weight(1f),
            )
            Box(
                Modifier.width(88.dp).height(116.dp)
                    .background(Color.White.copy(alpha = .92f), RoundedCornerShape(16.dp))
                    .border(2.dp, Green, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    if (remainingNames.isEmpty()) "✓" else guide.objectName,
                    color = DarkGreen,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (remainingNames.isEmpty()) 42.sp else 15.sp,
                    lineHeight = 18.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(8.dp),
                )
            }
            DiagramPartColumn(
                parts = rightParts,
                allParts = guide.parts,
                remainingNames = remainingNames,
                selectedName = selectedName,
                onPartClick = onPartClick,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun DiagramPartColumn(
    parts: List<GeneratedPart>,
    allParts: List<GeneratedPart>,
    remainingNames: Set<String>,
    selectedName: String?,
    onPartClick: (GeneratedPart) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        parts.forEach { part ->
            if (part.name in remainingNames) {
                val index = allParts.indexOf(part)
                Column(
                    Modifier.fillMaxWidth().heightIn(min = 58.dp)
                        .background(
                            if (selectedName == part.name) Mint else Color.White,
                            RoundedCornerShape(8.dp),
                        )
                        .border(
                            1.dp,
                            if (selectedName == part.name) Green else Line,
                            RoundedCornerShape(8.dp),
                        )
                        .clickable { onPartClick(part) }
                        .padding(horizontal = 9.dp, vertical = 7.dp),
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        part.name,
                        color = partColor(index),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        lineHeight = 14.sp,
                        maxLines = 2,
                    )
                    Text(part.role, color = Muted, fontSize = 9.sp, lineHeight = 11.sp, maxLines = 2)
                }
            } else {
                Spacer(Modifier.height(58.dp))
            }
        }
    }
}

/**
 * Runs the generated quiz and keeps the current question, answer, and score across recomposition.
 * The guide parser guarantees one question per generated part before this screen is opened.
 */
@Composable
fun GeneratedQuizScreen(
    guide: GeneratedGuide,
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    onHome: () -> Unit,
) {
    var index by rememberSaveable(guide.objectName) { mutableIntStateOf(0) }
    var selected by rememberSaveable(guide.objectName) { mutableIntStateOf(-1) }
    var score by rememberSaveable(guide.objectName) { mutableIntStateOf(0) }
    var finished by rememberSaveable(guide.objectName) { mutableStateOf(false) }

    Column(modifier.fillMaxSize().background(Paper)) {
        GeneratedHeader(
            if (finished) "QUIZ RESULTS" else "${guide.objectName.uppercase()} QUIZ",
            if (finished) "$score / ${guide.questions.size}" else "${index + 1} / ${guide.questions.size}",
            onBack,
        )
        if (finished) {
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Box(
                    Modifier.size(150.dp).background(Mint, RoundedCornerShape(75.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("$score/${guide.questions.size}", color = DarkGreen, fontSize = 36.sp, fontWeight = FontWeight.Bold)
                }
                Text("Nice work!", color = Ink, fontFamily = FontFamily.Serif, fontSize = 34.sp, fontWeight = FontWeight.Bold)
                Text("This quiz was generated by Gemini from your object.", color = Muted, textAlign = TextAlign.Center)
                Button(
                    onClick = {
                        index = 0
                        selected = -1
                        score = 0
                        finished = false
                    },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DarkGreen),
                ) { Text("Try again", fontWeight = FontWeight.Bold) }
                TextButton(onClick = onHome, modifier = Modifier.fillMaxWidth()) {
                    Text("Return home", color = Green, fontWeight = FontWeight.Bold)
                }
            }
        } else {
            val question = guide.questions[index]
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(13.dp),
            ) {
                LinearProgressIndicator(
                    progress = { (index + 1f) / guide.questions.size },
                    modifier = Modifier.fillMaxWidth().height(6.dp),
                    color = Green,
                    trackColor = Line,
                )
                Text("QUESTION ${index + 1}", color = Green, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                Text(question.prompt, color = Ink, fontFamily = FontFamily.Serif, fontSize = 27.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold)
                question.options.forEachIndexed { optionIndex, option ->
                    val answered = selected >= 0
                    val correct = optionIndex == question.answerIndex
                    val chosen = selected == optionIndex
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = 56.dp)
                            .background(
                                when {
                                    answered && correct -> Mint
                                    answered && chosen -> Pink
                                    else -> Color.White
                                },
                                RoundedCornerShape(8.dp),
                            )
                            .border(
                                1.dp,
                                when {
                                    answered && correct -> Green
                                    answered && chosen -> Red
                                    else -> Line
                                },
                                RoundedCornerShape(8.dp),
                            )
                            .clickable(enabled = !answered) {
                                selected = optionIndex
                                if (correct) score++
                            }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(option, modifier = Modifier.weight(1f), color = Ink, fontWeight = FontWeight.SemiBold)
                        if (answered && correct) Text("✓", color = Green, fontWeight = FontWeight.Bold)
                    }
                }
                if (selected >= 0) {
                    Text(question.explanation, color = Ink, modifier = Modifier.background(Mint, RoundedCornerShape(8.dp)).padding(14.dp))
                    Button(
                        onClick = {
                            if (index == guide.questions.lastIndex) finished = true
                            else {
                                index++
                                selected = -1
                            }
                        },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DarkGreen),
                    ) {
                        Text(if (index == guide.questions.lastIndex) "See results" else "Next question  →", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun GeneratedHeader(title: String, progress: String, onBack: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TextButton(onClick = onBack, modifier = Modifier.width(48.dp), contentPadding = PaddingValues(0.dp)) {
            Text("←", color = Ink, fontSize = 24.sp)
        }
        Text(title, modifier = Modifier.weight(1f), color = Ink, fontSize = 10.sp, letterSpacing = 1.3.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Text(progress, color = DarkGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.background(Mint, RoundedCornerShape(30.dp)).padding(horizontal = 9.dp, vertical = 6.dp))
    }
    HorizontalDivider(color = Line)
}

/**
 * Loading and retry surface for an open-ended Home search that requires Gemini generation.
 */
@Composable
fun AiSearchGenerationScreen(
    query: String,
    client: GeminiGuideClient,
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    onGuideReady: (GeneratedGuide) -> Unit,
) {
    var error by remember(query) { mutableStateOf<String?>(null) }
    var retryKey by remember { mutableIntStateOf(0) }

    LaunchedEffect(query, retryKey) {
        error = null
        client.generateForQuery(query)
            .onSuccess(onGuideReady)
            .onFailure { error = it.message ?: "Gemini could not generate this guide." }
    }

    Column(modifier.fillMaxSize().background(Paper)) {
        GeneratedHeader("GEMINI SEARCH", "", onBack)
        Column(
            Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            if (error == null) {
                CircularProgressIndicator(color = Green)
                Spacer(Modifier.height(18.dp))
                Text(
                    "Building “$query”",
                    color = Ink,
                    fontFamily = FontFamily.Serif,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Gemini is identifying the important parts and creating a quiz.",
                    color = Muted,
                    textAlign = TextAlign.Center,
                )
            } else {
                Text("Couldn’t build this guide", color = Ink, fontFamily = FontFamily.Serif, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                Text(error.orEmpty(), color = Red, textAlign = TextAlign.Center)
                if (!client.isConfigured) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "Set GEMINI_API_KEY in local.properties and rebuild.",
                        color = Ink,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                    )
                }
                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = { retryKey++ },
                    colors = ButtonDefaults.buttonColors(containerColor = DarkGreen),
                ) {
                    Text("Try again", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

private fun partColor(index: Int): Color = listOf(Green, Red, Gold, Color(0xFF5870B8), Color(0xFF8B5FA8))[index % 5]
