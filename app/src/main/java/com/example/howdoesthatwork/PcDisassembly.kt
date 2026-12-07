package com.example.howdoesthatwork

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class PcPart(
    val title: String,
    val shortLabel: String,
    val role: String,
    val description: String,
    val accent: Color
) {
    GPU("Graphics Card", "GPU", "Draws images", "The graphics card turns data into the pictures you see. Its processor handles many visual calculations at once, while its fans carry heat away.", Color(0xFFCF5148)),
    RAM("Memory", "RAM", "Holds active work", "RAM is the computer’s short-term workspace. Programs keep the information they need right now here because it is much faster to reach than storage.", Color(0xFF2C806A)),
    CPU("Processor", "CPU", "Follows instructions", "The CPU is the computer’s general-purpose brain. It fetches instructions, performs calculations, and coordinates work across the other components.", Color(0xFFE0A912)),
    STORAGE("Solid-state Drive", "SSD", "Stores files", "The SSD keeps apps, photos, and the operating system even when power is off. Flash memory makes it quiet and much faster than a mechanical hard drive.", Color(0xFF5870B8)),
    POWER("Power Supply", "PSU", "Distributes power", "The power supply converts electricity from the wall into the lower, steady voltages that the motherboard and every connected component can safely use.", Color(0xFF57625B))
}

@Composable
fun PcSuggestionCard(compact: Boolean = false, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().background(Cream, RoundedCornerShape(8.dp)).clickable(onClick = onClick)
            .padding(if (compact) 10.dp else 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (compact) 10.dp else 12.dp)
    ) {
        PcIllustration(Modifier.size(if (compact) 76.dp else 92.dp), compact = true)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("FEATURED TEARDOWN", color = Gold, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Text("Desktop PC", color = Ink, fontFamily = FontFamily.Serif, fontSize = (if (compact) 21 else 23).sp, fontWeight = FontWeight.Bold)
            Text("5 parts · About 5 min", color = Muted, fontSize = 15.sp)
        }
        Text("›", color = DarkGreen, fontSize = 28.sp)
    }
}

@Composable
fun PcDisassemblyScreen(
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    onQuiz: () -> Unit = {},
) {
    var remainingNames by rememberSaveable { mutableStateOf(PcPart.entries.map { it.name }.toSet()) }
    var selectedName by rememberSaveable { mutableStateOf<String?>(null) }
    val remaining = PcPart.entries.filter { it.name in remainingNames }.toSet()
    val selected = PcPart.entries.firstOrNull { it.name == selectedName }
    val removed = PcPart.entries.size - remaining.size
    val scrollState = rememberScrollState()

    LaunchedEffect(selectedName) {
        if (selectedName != null) scrollState.animateScrollTo(scrollState.maxValue)
    }

    Column(modifier.fillMaxSize().background(Paper).verticalScroll(scrollState)) {
        Row(Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack, modifier = Modifier.width(48.dp), contentPadding = PaddingValues(0.dp)) { Text("←", color = Ink, fontSize = 24.sp) }
            Text("DESKTOP PC TEARDOWN", Modifier.weight(1f), color = Ink, fontSize = 10.sp, letterSpacing = 1.4.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text("$removed / 5", color = DarkGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.background(Mint, RoundedCornerShape(40.dp)).padding(horizontal = 10.dp, vertical = 7.dp))
        }
        HorizontalDivider(color = Line)

        Column(Modifier.padding(horizontal = 24.dp, vertical = 20.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text("LOOK INSIDE", color = Green, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Text(if (remaining.isEmpty()) "Disassembled!" else "What’s inside a PC?", color = Ink, fontFamily = FontFamily.Serif, fontSize = 34.sp, lineHeight = 37.sp, fontWeight = FontWeight.Bold)
            Text(if (remaining.isEmpty()) "Every part has a different job, and together they turn electricity and instructions into useful work." else "Choose a component, learn its job, then remove it from the case.", color = Muted, fontSize = 15.sp, lineHeight = 21.sp)
        }

        BoxWithConstraints(Modifier.fillMaxWidth().background(Stage)) {
            val illustrationHeight = if (maxWidth < 380.dp) 225.dp else 260.dp
            Box(Modifier.fillMaxWidth().height(illustrationHeight)) {
                PcIllustration(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 8.dp),
                    visibleParts = remaining,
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
                    "You removed all five components and uncovered the jobs they perform.",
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
                    Text("Take the PC quiz  →", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = {
                        remainingNames = PcPart.entries.map { it.name }.toSet()
                        selectedName = null
                    },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                    shape = RoundedCornerShape(5.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, DarkGreen),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = DarkGreen),
                ) {
                    Text("Reassemble PC", fontWeight = FontWeight.Bold)
                }
                TextButton(
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                ) {
                    Text("Return to home", color = Green, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(12.dp))
            } else {
                Text("CHOOSE A COMPONENT", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                PcPart.entries.filter { it in remaining }.chunked(2).forEach { rowParts ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        rowParts.forEach { part ->
                            val isSelected = part == selected
                            Surface(color = if (isSelected) part.accent.copy(alpha = .13f) else Color.White, shape = RoundedCornerShape(7.dp), border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) part.accent else Line), modifier = Modifier.weight(1f).clickable { selectedName = part.name }) {
                                Column(Modifier.padding(12.dp)) {
                                    Text(part.shortLabel, color = part.accent, fontWeight = FontWeight.Bold)
                                    Text(part.role, color = Muted, fontSize = 11.sp)
                                }
                            }
                        }
                        if (rowParts.size == 1) Spacer(Modifier.weight(1f))
                    }
                }

                selected?.let { part ->
                    Column(Modifier.fillMaxWidth().border(1.dp, part.accent, RoundedCornerShape(8.dp)).background(part.accent.copy(alpha = .08f), RoundedCornerShape(8.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        PcPartCloseUp(part, Modifier.fillMaxWidth().height(150.dp))
                        Text(part.title, color = Ink, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 24.sp)
                        Text(part.description, color = Muted, fontSize = 14.sp, lineHeight = 20.sp)
                        Button(onClick = { remainingNames = remainingNames - part.name; selectedName = null }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp), shape = RoundedCornerShape(5.dp), colors = ButtonDefaults.buttonColors(containerColor = part.accent)) {
                            Text("Remove ${part.title.lowercase()}  ›", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PcPartCloseUp(part: PcPart, modifier: Modifier = Modifier) {
    Canvas(
        modifier.background(Color.White.copy(alpha = .7f), RoundedCornerShape(7.dp))
            .semantics { contentDescription = "Detailed view of " + part.title }
    ) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val unit = minOf(size.width / 300f, size.height / 130f)
        fun p(x: Float, y: Float) = Offset(cx + x * unit, cy + y * unit)
        fun s(w: Float, h: Float) = Size(w * unit, h * unit)
        val line = 2f * unit

        when (part) {
            PcPart.GPU -> {
                drawRoundRect(part.accent, p(-130f, -40f), s(260f, 80f), CornerRadius(7f * unit))
                listOf(-65f, 45f).forEach { fanX ->
                    drawCircle(Color(0xFFFAE4E2), 31f * unit, p(fanX, 0f))
                    drawCircle(part.accent, 9f * unit, p(fanX, 0f))
                    repeat(6) { blade ->
                        rotate(blade * 60f, p(fanX, 0f)) {
                            drawOval(part.accent.copy(alpha = .7f), p(fanX + 8f, -5f), s(18f, 10f))
                        }
                    }
                }
                repeat(9) { index -> drawRect(Gold, p(-105f + index * 12f, 40f), s(7f, 9f)) }
                drawRect(Color(0xFF39423D), p(99f, -28f), s(18f, 56f))
            }
            PcPart.RAM -> {
                drawRoundRect(part.accent, p(-125f, -24f), s(250f, 48f), CornerRadius(4f * unit))
                repeat(8) { index ->
                    drawRoundRect(Color(0xFF183F35), p(-105f + index * 29f, -14f), s(20f, 28f), CornerRadius(2f * unit))
                    drawRect(Gold, p(-105f + index * 29f, 24f), s(15f, 9f))
                }
                drawRect(Color.White.copy(alpha = .5f), p(-8f, -24f), s(16f, 7f))
            }
            PcPart.CPU -> {
                drawRoundRect(Gold, p(-58f, -58f), s(116f, 116f), CornerRadius(7f * unit))
                drawRoundRect(Color(0xFFD7D9D5), p(-43f, -43f), s(86f, 86f), CornerRadius(5f * unit))
                drawRoundRect(Color(0xFFB9BFBA), p(-32f, -32f), s(64f, 64f), CornerRadius(3f * unit), style = Stroke(line))
                repeat(7) { index ->
                    drawCircle(Color(0xFF8B7130), 2f * unit, p(-50f + index * 17f, -50f))
                    drawCircle(Color(0xFF8B7130), 2f * unit, p(-50f + index * 17f, 50f))
                }
            }
            PcPart.STORAGE -> {
                drawRoundRect(part.accent, p(-115f, -38f), s(230f, 76f), CornerRadius(8f * unit))
                drawRoundRect(Color(0xFF263653), p(-91f, -22f), s(62f, 44f), CornerRadius(3f * unit))
                repeat(3) { index -> drawRoundRect(Color(0xFF263653), p(-15f + index * 42f, -12f), s(30f, 24f), CornerRadius(2f * unit)) }
                drawCircle(Gold, 5f * unit, p(-103f, 0f))
                drawCircle(Gold, 5f * unit, p(103f, 0f))
            }
            PcPart.POWER -> {
                drawRoundRect(part.accent, p(-92f, -55f), s(184f, 110f), CornerRadius(7f * unit))
                drawCircle(Color(0xFF242A26), 43f * unit, p(-32f, 0f), style = Stroke(5f * unit))
                repeat(8) { spoke ->
                    rotate(spoke * 45f, p(-32f, 0f)) {
                        drawLine(Color(0xFF242A26), p(-32f, 0f), p(8f, 0f), 3f * unit)
                    }
                }
                drawCircle(Color(0xFF242A26), 8f * unit, p(-32f, 0f))
                drawRect(Color(0xFF242A26), p(38f, -30f), s(31f, 23f))
                drawCircle(Color(0xFFCF5148), 5f * unit, p(53f, 25f))
            }
        }
    }
}

@Composable
fun PcIllustration(
    modifier: Modifier = Modifier,
    visibleParts: Set<PcPart> = PcPart.entries.toSet(),
    highlighted: PcPart? = null,
    compact: Boolean = false,
    onPartClick: (PcPart) -> Unit = {},
) {
    val interactiveModifier = if (compact) modifier else modifier.pointerInput(visibleParts) {
        detectTapGestures { tap ->
            val scale = minOf(size.width / 330f, size.height / 270f)
            val originX = (size.width - 330f * scale) / 2f
            val originY = (size.height - 270f * scale) / 2f
            val x = (tap.x - originX) / scale
            val y = (tap.y - originY) / scale
            val tappedPart = when {
                x in 18f..188f && y in 116f..172f -> PcPart.GPU
                x in 178f..226f && y in 56f..139f -> PcPart.RAM
                x in 125f..188f && y in 60f..123f -> PcPart.CPU
                x in 261f..324f && y in 171f..219f -> PcPart.STORAGE
                x in 83f..168f && y in 164f..223f -> PcPart.POWER
                else -> null
            }
            if (tappedPart in visibleParts) tappedPart?.let(onPartClick)
        }
    }
    Canvas(interactiveModifier.semantics { contentDescription = "Exploded desktop PC with " + visibleParts.joinToString { it.title } }) {
        val scale = minOf(size.width / 330f, size.height / 270f)
        val origin = Offset((size.width - 330f * scale) / 2f, (size.height - 270f * scale) / 2f)
        fun p(x: Float, y: Float) = Offset(origin.x + x * scale, origin.y + y * scale)
        fun s(w: Float, h: Float) = Size(w * scale, h * scale)
        fun color(part: PcPart) = if (highlighted == part) part.accent else part.accent.copy(alpha = .88f)

        drawRoundRect(Color.White, p(55f, 18f), s(220f, 234f), CornerRadius(16f * scale), style = Stroke(3f * scale))
        drawRoundRect(Color(0xFFDCE4DD), p(72f, 35f), s(186f, 199f), CornerRadius(8f * scale))
        drawRoundRect(Color(0xFFF4F6F1), p(83f, 47f), s(164f, 175f), CornerRadius(5f * scale))
        drawCircle(Line, 24f * scale, p(217f, 78f), style = Stroke(3f * scale))
        drawCircle(Line, 16f * scale, p(217f, 78f), style = Stroke(2f * scale))

        if (PcPart.POWER in visibleParts) {
            drawRoundRect(color(PcPart.POWER), p(93f, 174f), s(65f, 39f), CornerRadius(5f * scale))
            drawCircle(Color(0xFF303833), 13f * scale, p(124f, 193f), style = Stroke(2f * scale))
        }
        if (PcPart.CPU in visibleParts) {
            drawRoundRect(color(PcPart.CPU), p(135f, 70f), s(43f, 43f), CornerRadius(4f * scale))
            drawRoundRect(Color(0xFFFFE899), p(142f, 77f), s(29f, 29f), CornerRadius(3f * scale))
        }
        if (PcPart.RAM in visibleParts) {
            drawRoundRect(color(PcPart.RAM), p(188f, 66f), s(12f, 63f), CornerRadius(2f * scale))
            drawRoundRect(color(PcPart.RAM), p(204f, 66f), s(12f, 63f), CornerRadius(2f * scale))
        }
        if (PcPart.GPU in visibleParts) {
            val gpuX = if (compact) 104f else 24f
            drawRoundRect(color(PcPart.GPU), p(gpuX, 126f), s(158f, 35f), CornerRadius(5f * scale))
            drawCircle(Color(0xFFFAE4E2), 12f * scale, p(gpuX + 33f, 143f), style = Stroke(3f * scale))
            drawCircle(Color(0xFFFAE4E2), 12f * scale, p(gpuX + 126f, 143f), style = Stroke(3f * scale))
        }
        if (PcPart.STORAGE in visibleParts) {
            val storageX = if (compact) 173f else 271f
            drawRoundRect(color(PcPart.STORAGE), p(storageX, 181f), s(43f, 28f), CornerRadius(4f * scale))
            drawLine(Color.White.copy(alpha = .7f), p(storageX + 8f, 190f), p(storageX + 35f, 190f), 2f * scale)
        }
        if (!compact) {
            drawLine(Line, p(24f, 168f), p(75f, 151f), 2f * scale)
            drawLine(Line, p(272f, 195f), p(247f, 195f), 2f * scale)
        }
    }
}
