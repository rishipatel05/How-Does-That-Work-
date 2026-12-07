package com.example.howdoesthatwork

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
import androidx.compose.ui.tooling.preview.Preview
import com.example.howdoesthatwork.ui.theme.HowDoesThatWorkTheme

@Composable
fun FanDisassemblyScreen(modifier: Modifier = Modifier, onBack: () -> Unit, onQuiz: () -> Unit = {}) {
    var remainingNames by rememberSaveable { mutableStateOf(ArrayList(FanPart.entries.map { it.name })) }
    var selectedName by rememberSaveable { mutableStateOf<String?>(null) }
    val remaining = FanPart.entries.filter { it.name in remainingNames }.toSet()
    val selected = FanPart.entries.firstOrNull { it.name == selectedName }
    val removed = FanPart.entries.size - remaining.size
    val scrollState = rememberScrollState()

    LaunchedEffect(selectedName, removed) {
        if (selectedName != null) {
            scrollState.animateScrollTo(scrollState.maxValue)
        } else {
            scrollState.scrollTo(0)
        }
    }
    androidx.activity.compose.BackHandler {
        if (selectedName != null) selectedName = null else onBack()
    }

    Column(modifier.fillMaxSize().background(Paper).verticalScroll(scrollState)) {
        Row(Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = { if (selectedName != null) selectedName = null else onBack() }, modifier = Modifier.width(48.dp), contentPadding = PaddingValues(0.dp)) { Text("←", color = Ink, fontSize = 24.sp) }
            Text("COOLING FAN TEARDOWN", Modifier.weight(1f), color = Ink, fontSize = 10.sp, letterSpacing = 1.4.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text("$removed of ${FanPart.entries.size}\nparts removed", color = DarkGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.background(Mint, RoundedCornerShape(40.dp)).padding(horizontal = 10.dp, vertical = 7.dp))
        }
        HorizontalDivider(color = Line)

        Column(Modifier.padding(horizontal = 24.dp, vertical = 20.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text("COOLING SYSTEM", color = Green, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Text(if (remaining.isEmpty()) "Disassembled!" else "What’s inside a fan?", color = Ink, fontFamily = FontFamily.Serif, fontSize = 34.sp, lineHeight = 37.sp, fontWeight = FontWeight.Bold)
            Text(if (remaining.isEmpty()) "The cable supplies power to the motor. The bearing supports rotation, the blades move air, and the frame holds the system in place." else "Tap a part in the fan or choose its card to learn what it does.", color = Muted, fontSize = 15.sp, lineHeight = 21.sp)
        }

        BoxWithConstraints(Modifier.fillMaxWidth().background(Stage)) {
            val illustrationHeight = if (maxWidth < 380.dp) 225.dp else 260.dp
            Box(Modifier.fillMaxWidth().height(illustrationHeight)) {
                FanIllustration(
                    modifier = Modifier.fillMaxSize().padding(start = 10.dp, end = 10.dp, top = 8.dp, bottom = 38.dp),
                    parts = remaining,
                    interactive = true,
                    highlighted = selected,
                    onPartClick = { selectedName = it.name },
                )
                Text(
                    if (remaining.isEmpty()) "All components removed" else "Tap a part · ${remaining.size} remaining",
                    modifier = Modifier.align(Alignment.BottomCenter).padding(8.dp)
                        .background(Color.White.copy(alpha = .92f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    color = DarkGreen,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (remaining.isEmpty()) {
                Text(
                    "DISASSEMBLED!",
                    color = Green,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                )
                Text(
                    "You removed all five components. Together they turn electrical power into airflow that carries heat away.",
                    color = Muted,
                    fontSize = 15.sp,
                    lineHeight = 21.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                Button(
                    onClick = onQuiz,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                    shape = RoundedCornerShape(5.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DarkGreen),
                ) {
                    Text("Take the cooling fan quiz  →", fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = {
                        remainingNames = ArrayList(FanPart.entries.map { it.name })
                        selectedName = null
                    },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                    shape = RoundedCornerShape(5.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DarkGreen),
                ) {
                    Text("Reassemble fan", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                    shape = RoundedCornerShape(5.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, DarkGreen),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = DarkGreen),
                ) {
                    Text("Return to home", fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(12.dp))
            } else {
                if (FanPart.HUB in remaining && FanPart.BEARING in remaining) {
                    Text("The bearing sits behind the motor hub. Select its card for a cutaway view, or remove the hub to reveal it.", color = Muted, fontSize = 12.sp, lineHeight = 17.sp)
                }
                Text("CHOOSE A COMPONENT", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                FanPart.entries.filter { it in remaining }.chunked(2).forEach { rowParts ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        rowParts.forEach { part ->
                            val isSelected = part == selected
                            Surface(color = if (isSelected) part.accent.copy(alpha = .13f) else Color.White, shape = RoundedCornerShape(7.dp), border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) part.accent else Line), modifier = Modifier.weight(1f).clickable { selectedName = part.name }) {
                                Column(Modifier.padding(12.dp)) {
                                    Text(part.title, color = if (part == FanPart.HUB) Ink else part.accent, fontWeight = FontWeight.Bold)
                                    Text(part.category, color = Muted, fontSize = 11.sp)
                                }
                            }
                        }
                        if (rowParts.size == 1) Spacer(Modifier.weight(1f))
                    }
                }

                selected?.let { part ->
                    Column(Modifier.fillMaxWidth().border(1.dp, part.accent, RoundedCornerShape(8.dp)).background(part.accent.copy(alpha = .08f), RoundedCornerShape(8.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        FanIllustration(Modifier.fillMaxWidth().height(150.dp), parts = setOf(part), rings = false, highlighted = part)
                        Text(part.title, color = Ink, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 24.sp)
                        Text("WHAT IT DOES", color = if (part == FanPart.HUB) DarkGreen else part.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        Text(part.description, color = Muted, fontSize = 14.sp, lineHeight = 20.sp)
                        Text("WHY IT MATTERS", color = if (part == FanPart.HUB) DarkGreen else part.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        Text(part.importance, color = Muted, fontSize = 14.sp, lineHeight = 20.sp)
                        Button(onClick = { remainingNames = ArrayList(remainingNames - part.name); selectedName = null }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp), shape = RoundedCornerShape(5.dp), colors = ButtonDefaults.buttonColors(containerColor = part.accent, contentColor = if (part == FanPart.HUB) Ink else Color.White)) {
                            Text("Remove ${part.title.lowercase()}  ›", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}


@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun FanDisassemblyPreview() {
    HowDoesThatWorkTheme(darkTheme = false, dynamicColor = false) {
        FanDisassemblyScreen(onBack = {})
    }
}
