package com.example.howdoesthatwork

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun PrototypeBottomBar(
    currentDestination: String,
    onHome: () -> Unit,
    onQuizzes: () -> Unit,
    onApiKey: () -> Unit,
) {
    NavigationBar(containerColor = androidx.compose.ui.graphics.Color.White, tonalElevation = 2.dp) {
        NavigationBarItem(
            selected = currentDestination == "home",
            onClick = onHome,
            icon = { Text("⌂", fontSize = 22.sp) },
            label = { Text("Explore") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = DarkGreen,
                selectedTextColor = DarkGreen,
                indicatorColor = Mint,
            ),
        )
        NavigationBarItem(
            selected = currentDestination == "quizzes",
            onClick = onQuizzes,
            icon = { Text("✓", fontSize = 20.sp, fontWeight = FontWeight.Bold) },
            label = { Text("Quizzes") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = DarkGreen,
                selectedTextColor = DarkGreen,
                indicatorColor = Mint,
            ),
        )
        NavigationBarItem(
            selected = currentDestination == "apiKey",
            onClick = onApiKey,
            icon = { Text("⌘", fontSize = 19.sp, fontWeight = FontWeight.Bold) },
            label = { Text("API Key") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = DarkGreen,
                selectedTextColor = DarkGreen,
                indicatorColor = Mint,
            ),
        )
    }
}

@Composable
fun QuizHistoryScreen(
    scores: List<Int>,
    modifier: Modifier = Modifier,
    onTakePcQuiz: () -> Unit,
    fanScores: List<Int> = emptyList(),
    onTakeFanQuiz: () -> Unit = {},
    tvScores: List<Int> = emptyList(),
    onTakeTvQuiz: () -> Unit = {},
) {
    val attemptCount = scores.size + fanScores.size + tvScores.size
    Column(modifier.fillMaxSize().background(Paper).verticalScroll(rememberScrollState())) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "YOUR QUIZZES",
                modifier = Modifier.weight(1f),
                color = Ink,
                fontSize = 11.sp,
                letterSpacing = 1.5.sp,
                fontWeight = FontWeight.Bold,
            )
            if (attemptCount > 0) {
                Text(
                    "${attemptCount} ${if (attemptCount == 1) "attempt" else "attempts"}",
                    color = DarkGreen,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.background(Mint, RoundedCornerShape(30.dp))
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                )
            }
        }
        HorizontalDivider(color = Line)

        Column(
            Modifier.padding(horizontal = 24.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                "KEEP LEARNING",
                color = Green,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
            )
            Text(
                "Quiz history",
                color = Ink,
                fontFamily = FontFamily.Serif,
                fontSize = 34.sp,
                lineHeight = 38.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                "Review your past results or test what you remember about the objects you explored.",
                color = Muted,
                fontSize = 15.sp,
                lineHeight = 21.sp,
            )

            if (attemptCount == 0) {
                Column(
                    Modifier.fillMaxWidth().background(Mint, RoundedCornerShape(12.dp))
                        .padding(horizontal = 20.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text("?", color = Green, fontSize = 34.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "No quizzes yet",
                        color = Ink,
                        fontFamily = FontFamily.Serif,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        "Complete a quiz and your score will appear here.",
                        color = Muted,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        textAlign = TextAlign.Center,
                    )
                }
            } else {
                Text(
                    "RECENT ATTEMPTS",
                    color = Muted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                )
                listOf("Desktop PC" to scores, "Cooling Fan" to fanScores, "Smart Television" to tvScores).forEach { (objectName, objectScores) ->
                    if (objectScores.isNotEmpty()) {
                        objectScores.forEachIndexed { index, score ->
                            val isBest = score == objectScores.maxOrNull()
                            Row(
                                Modifier.fillMaxWidth().background(
                                    if (isBest) Mint else androidx.compose.ui.graphics.Color.White,
                                    RoundedCornerShape(10.dp),
                                ).padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                Box(
                                    Modifier.size(54.dp).background(
                                        if (score >= 3) Green else Gold,
                                        RoundedCornerShape(27.dp),
                                    ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text("$score/5", color = androidx.compose.ui.graphics.Color.White, fontWeight = FontWeight.Bold)
                                }
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(objectName, color = Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text(
                                        if (index == 0) "Most recent attempt" else "Earlier attempt",
                                        color = Muted,
                                        fontSize = 12.sp,
                                    )
                                }
                                if (isBest) {
                                    Text("BEST", color = DarkGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                                }
                            }
                        }
                    }
                }
            }

            Button(
                onClick = onTakePcQuiz,
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                shape = RoundedCornerShape(5.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DarkGreen),
            ) {
                Text(if (scores.isEmpty()) "Take the PC quiz" else "Take PC quiz again", fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = onTakeFanQuiz,
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                shape = RoundedCornerShape(5.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DarkGreen),
            ) {
                Text(if (fanScores.isEmpty()) "Take the cooling fan quiz" else "Take cooling fan quiz again", fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = onTakeTvQuiz,
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                shape = RoundedCornerShape(5.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DarkGreen),
            ) {
                Text(if (tvScores.isEmpty()) "Take the Smart TV quiz" else "Take Smart TV quiz again", fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}
