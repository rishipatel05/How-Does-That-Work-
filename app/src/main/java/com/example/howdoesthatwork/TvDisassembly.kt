package com.example.howdoesthatwork

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class TvPart(
    val title: String,
    val shortLabel: String,
    val role: String,
    val description: String,
    val accent: Color
) {
    PANEL("Display Panel", "Panel", "Renders picture", "The display panel uses LEDs or liquid crystals to project millions of colors and high-definition visual frames.", Color(0xFF3B729E)),
    MAIN_BOARD("Main Circuit Board", "Motherboard", "Processes signals", "The motherboard decodes video and audio signals, runs smart TV software, and routes commands from your remote control.", Color(0xFFCF5148)),
    POWER_BOARD("Power Supply Unit", "PSU", "Regulates voltage", "The power supply converts household AC power into safe, steady low-voltage DC currents required by microchips and screen backlights.", Color(0xFFE0A912)),
    SPEAKERS("Stereo Speakers", "Audio", "Outputs sound", "Integrated audio drivers convert digital audio frequencies into physical sound waves to produce clear speech and music.", Color(0xFF2C806A)),
    FRAME("Frame & Stand", "Chassis", "Holds structure", "The outer bezel, protective rear casing, and heavy base stand support the heavy display screen and keep internal electronics aligned.", Color(0xFF57625B))
}

@Composable
fun TvSuggestionCard(compact: Boolean = false, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().background(Mint, RoundedCornerShape(8.dp)).clickable(onClick = onClick)
            .padding(if (compact) 10.dp else 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (compact) 10.dp else 12.dp)
    ) {
        TvIllustration(Modifier.size(if (compact) 76.dp else 92.dp), compact = true)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("POPULAR TEARDOWN", color = Green, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Text("Smart Television", color = Ink, fontFamily = FontFamily.Serif, fontSize = (if (compact) 21 else 23).sp, fontWeight = FontWeight.Bold)
            Text("5 parts · About 4 min", color = Muted, fontSize = 15.sp)
        }
        Text("›", color = DarkGreen, fontSize = 28.sp)
    }
}

@Composable
fun TvDisassemblyScreen(modifier: Modifier = Modifier, onBack: () -> Unit, onQuiz: () -> Unit = {}) {
    var remainingNames by rememberSaveable { mutableStateOf(TvPart.entries.map { it.name }.toSet()) }
    var selectedName by rememberSaveable { mutableStateOf<String?>(null) }
    val remaining = TvPart.entries.filter { it.name in remainingNames }.toSet()
    val selected = TvPart.entries.firstOrNull { it.name == selectedName }
    val removed = TvPart.entries.size - remaining.size
    val scrollState = rememberScrollState()

    LaunchedEffect(selectedName) {
        if (selectedName != null) scrollState.animateScrollTo(scrollState.maxValue)
    }

    Column(modifier.fillMaxSize().background(Paper).verticalScroll(scrollState)) {
        Row(Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack, modifier = Modifier.width(48.dp), contentPadding = PaddingValues(0.dp)) { Text("←", color = Ink, fontSize = 24.sp) }
            Text("SMART TV TEARDOWN", Modifier.weight(1f), color = Ink, fontSize = 10.sp, letterSpacing = 1.4.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text("$removed / 5", color = DarkGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.background(Mint, RoundedCornerShape(40.dp)).padding(horizontal = 10.dp, vertical = 7.dp))
        }
        HorizontalDivider(color = Line)

        Column(Modifier.padding(horizontal = 24.dp, vertical = 20.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text("LOOK INSIDE", color = Green, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Text(if (remaining.isEmpty()) "Disassembled!" else "What’s inside a TV?", color = Ink, fontFamily = FontFamily.Serif, fontSize = 34.sp, lineHeight = 37.sp, fontWeight = FontWeight.Bold)
            Text(
                if (remaining.isEmpty()) "You’ve removed all internal modules and uncovered how a TV converts power and data into picture and sound."
                else "Choose a component or tap the TV directly to learn its job and remove it.",
                color = Muted,
                fontSize = 15.sp,
                lineHeight = 21.sp
            )
        }

        BoxWithConstraints(Modifier.fillMaxWidth().background(Stage)) {
            val illustrationHeight = if (maxWidth < 380.dp) 225.dp else 260.dp
            Box(Modifier.fillMaxWidth().height(illustrationHeight)) {
                TvIllustration(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 8.dp),
                    visibleParts = remaining,
                    highlighted = selected,
                    onPartClick = { selectedName = it.name },
                )
                Text(
                    if (remaining.isEmpty()) "All TV modules removed" else "Tap a part · ${remaining.size} remaining",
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
                    "You removed all five television components and learned how visual data and power flow.",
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
                    colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Ink),
                ) {
                    Text("Take TV Quiz →", fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = {
                        remainingNames = TvPart.entries.map { it.name }.toSet()
                        selectedName = null
                    },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                    shape = RoundedCornerShape(5.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DarkGreen),
                ) {
                    Text("Reassemble TV", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                    shape = RoundedCornerShape(5.dp),
                    border = BorderStroke(1.dp, DarkGreen),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = DarkGreen),
                ) {
                    Text("Return to home", fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(12.dp))
            } else {
                Text("CHOOSE A COMPONENT", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                TvPart.entries.filter { it in remaining }.chunked(2).forEach { rowParts ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        rowParts.forEach { part ->
                            val isSelected = part == selected
                            Surface(
                                color = if (isSelected) part.accent.copy(alpha = .13f) else Color.White,
                                shape = RoundedCornerShape(7.dp),
                                border = BorderStroke(1.dp, if (isSelected) part.accent else Line),
                                modifier = Modifier.weight(1f).clickable { selectedName = part.name }
                            ) {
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
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .border(1.dp, part.accent, RoundedCornerShape(8.dp))
                            .background(part.accent.copy(alpha = .08f), RoundedCornerShape(8.dp))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TvPartCloseUp(part, Modifier.fillMaxWidth().height(150.dp))
                        Text(part.title, color = Ink, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 24.sp)
                        Text(part.description, color = Muted, fontSize = 14.sp, lineHeight = 20.sp)
                        Button(
                            onClick = {
                                remainingNames = remainingNames - part.name
                                selectedName = null
                            },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                            shape = RoundedCornerShape(5.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = part.accent)
                        ) {
                            Text("Remove ${part.title.lowercase()}  ›", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TvPartCloseUp(part: TvPart, modifier: Modifier = Modifier) {
    Canvas(
        modifier
            .background(Color.White.copy(alpha = .7f), RoundedCornerShape(7.dp))
            .semantics { contentDescription = "Detailed view of " + part.title }
    ) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val unit = minOf(size.width / 300f, size.height / 130f)
        fun p(x: Float, y: Float) = Offset(cx + x * unit, cy + y * unit)
        fun s(w: Float, h: Float) = Size(w * unit, h * unit)

        when (part) {
            TvPart.PANEL -> {
                // Screen display surface
                drawRoundRect(part.accent, p(-120f, -45f), s(240f, 90f), CornerRadius(6f * unit))
                drawRoundRect(Color(0xFFE8F1F8), p(-114f, -39f), s(228f, 78f), CornerRadius(4f * unit))
                // Glass reflection path
                val path = Path().apply {
                    moveTo(cx - 114f * unit, cy - 39f * unit)
                    lineTo(cx - 30f * unit, cy - 39f * unit)
                    lineTo(cx - 80f * unit, cy + 39f * unit)
                    lineTo(cx - 114f * unit, cy + 39f * unit)
                    close()
                }
                drawPath(path, Color.White.copy(alpha = 0.5f))
                // RGB subpixel indicator
                drawRect(part.accent, p(70f, -32f), s(34f, 18f))
                drawRect(Color(0xFFD53F40), p(73f, -29f), s(8f, 12f))
                drawRect(Color(0xFF2C806A), p(83f, -29f), s(8f, 12f))
                drawRect(Color(0xFF3B729E), p(93f, -29f), s(8f, 12f))
            }
            TvPart.MAIN_BOARD -> {
                drawRoundRect(part.accent, p(-90f, -48f), s(180f, 96f), CornerRadius(6f * unit))
                drawRoundRect(Color.White, p(-40f, -25f), s(50f, 50f), CornerRadius(4f * unit))
                drawRoundRect(part.accent, p(-32f, -17f), s(34f, 34f), CornerRadius(3f * unit))
                // HDMI / Port blocks
                drawRect(Ink, p(72f, -35f), s(16f, 22f))
                drawRect(Ink, p(72f, -5f), s(16f, 22f))
                drawRect(Ink, p(72f, 25f), s(16f, 16f))
                // Circuit traces
                drawLine(Color.White, p(-70f, -20f), p(-40f, -10f), 2f * unit)
                drawLine(Color.White, p(-70f, 10f), p(-40f, 10f), 2f * unit)
                drawLine(Color.White, p(10f, 0f), p(72f, -24f), 2f * unit)
            }
            TvPart.POWER_BOARD -> {
                drawRoundRect(part.accent, p(-90f, -48f), s(180f, 96f), CornerRadius(6f * unit))
                // Transformer coil block
                drawRoundRect(Color(0xFFFCF8E3), p(-65f, -30f), s(50f, 60f), CornerRadius(5f * unit))
                drawCircle(part.accent, 14f * unit, p(-40f, 0f))
                // Capacitors
                drawCircle(Color.White, 12f * unit, p(20f, -20f))
                drawCircle(Color.White, 12f * unit, p(20f, 15f))
                // AC power plug port
                drawRect(Ink, p(62f, -20f), s(18f, 40f))
            }
            TvPart.SPEAKERS -> {
                drawRoundRect(part.accent, p(-110f, -25f), s(220f, 50f), CornerRadius(8f * unit))
                listOf(-60f, 60f).forEach { spkX ->
                    drawCircle(Ink, 20f * unit, p(spkX, 0f))
                    drawCircle(Color(0xFFE9B91F), 10f * unit, p(spkX, 0f))
                    drawCircle(Color.White, 4f * unit, p(spkX, 0f))
                }
                drawLine(Color.White.copy(alpha = 0.6f), p(-30f, 0f), p(30f, 0f), 2f * unit)
            }
            TvPart.FRAME -> {
                // TV Frame and stand
                drawRoundRect(part.accent, p(-110f, -48f), s(220f, 80f), CornerRadius(8f * unit))
                drawRoundRect(Color.White, p(-102f, -40f), s(204f, 64f), CornerRadius(5f * unit))
                drawRect(part.accent, p(-12f, 32f), s(24f, 22f))
                drawRoundRect(part.accent, p(-50f, 50f), s(100f, 10f), CornerRadius(5f * unit))
            }
        }
    }
}

@Composable
fun TvIllustration(
    modifier: Modifier = Modifier,
    visibleParts: Set<TvPart> = TvPart.entries.toSet(),
    highlighted: TvPart? = null,
    compact: Boolean = false,
    onPartClick: (TvPart) -> Unit = {},
) {
    val interactiveModifier = if (compact) modifier else modifier.pointerInput(visibleParts) {
        detectTapGestures { tap ->
            val scale = minOf(size.width / 330f, size.height / 270f)
            val originX = (size.width - 330f * scale) / 2f
            val originY = (size.height - 270f * scale) / 2f
            val x = (tap.x - originX) / scale
            val y = (tap.y - originY) / scale
            val tappedPart = when {
                x in 165f..265f && y in 55f..155f -> TvPart.MAIN_BOARD
                x in 65f..155f && y in 55f..155f -> TvPart.POWER_BOARD
                x in 50f..280f && y in 160f..195f -> TvPart.SPEAKERS
                x in 45f..285f && y in 35f..160f -> TvPart.PANEL
                x in 30f..300f && y in 20f..225f -> TvPart.FRAME
                else -> null
            }
            if (tappedPart in visibleParts) tappedPart?.let(onPartClick)
        }
    }

    Canvas(interactiveModifier.semantics { contentDescription = "Exploded TV with " + visibleParts.joinToString { it.title } }) {
        val scale = minOf(size.width / 330f, size.height / 270f)
        val origin = Offset((size.width - 330f * scale) / 2f, (size.height - 270f * scale) / 2f)
        fun p(x: Float, y: Float) = Offset(origin.x + x * scale, origin.y + y * scale)
        fun s(w: Float, h: Float) = Size(w * scale, h * scale)
        fun color(part: TvPart) = if (highlighted == part) part.accent else part.accent.copy(alpha = .88f)

        // 1. FRAME & STAND
        if (TvPart.FRAME in visibleParts) {
            val fColor = color(TvPart.FRAME)
            drawRect(fColor, p(155f, 192f), s(20f, 28f))
            drawRoundRect(fColor, p(110f, 216f), s(110f, 12f), CornerRadius(6f * scale))
            drawRoundRect(fColor, p(36f, 25f), s(258f, 168f), CornerRadius(12f * scale))
            drawRoundRect(Color(0xFFF8F9F3), p(44f, 33f), s(242f, 152f), CornerRadius(8f * scale))
        } else if (visibleParts.isNotEmpty()) {
            drawRoundRect(Line, p(36f, 25f), s(258f, 168f), CornerRadius(12f * scale), style = Stroke(2f * scale))
            drawRoundRect(Line, p(110f, 216f), s(110f, 12f), CornerRadius(6f * scale), style = Stroke(2f * scale))
        }

        // 2. DISPLAY PANEL
        if (TvPart.PANEL in visibleParts) {
            val pColor = color(TvPart.PANEL)
            drawRoundRect(pColor, p(46f, 35f), s(238f, 148f), CornerRadius(6f * scale))
            drawRoundRect(Color(0xFFE8F1F8), p(52f, 41f), s(226f, 136f), CornerRadius(4f * scale))
            // Reflection
            val path = Path().apply {
                moveTo(origin.x + 52f * scale, origin.y + 41f * scale)
                lineTo(origin.x + 120f * scale, origin.y + 41f * scale)
                lineTo(origin.x + 70f * scale, origin.y + 177f * scale)
                lineTo(origin.x + 52f * scale, origin.y + 177f * scale)
                close()
            }
            drawPath(path, Color.White.copy(alpha = 0.45f))
        }

        // 3. MAIN CIRCUIT BOARD
        if (TvPart.MAIN_BOARD in visibleParts) {
            val mColor = color(TvPart.MAIN_BOARD)
            val panelX = if (compact) 160f else 170f
            drawRoundRect(mColor, p(panelX, 58f), s(98f, 105f), CornerRadius(6f * scale))
            drawRoundRect(Color.White, p(panelX + 25f, 78f), s(30f, 30f), CornerRadius(4f * scale))
            drawRect(Ink, p(panelX + 86f, 70f), s(12f, 18f))
            drawRect(Ink, p(panelX + 86f, 95f), s(12f, 18f))
        }

        // 4. POWER SUPPLY UNIT
        if (TvPart.POWER_BOARD in visibleParts) {
            val psuColor = color(TvPart.POWER_BOARD)
            val psuX = if (compact) 65f else 62f
            drawRoundRect(psuColor, p(psuX, 58f), s(92f, 105f), CornerRadius(6f * scale))
            drawRoundRect(Color(0xFFFCF8E3), p(psuX + 15f, 72f), s(32f, 36f), CornerRadius(4f * scale))
            drawCircle(Color.White, 8f * scale, p(psuX + 68f, 78f))
            drawCircle(Color.White, 8f * scale, p(psuX + 68f, 102f))
        }

        // 5. INTERNAL SPEAKERS
        if (TvPart.SPEAKERS in visibleParts) {
            val sColor = color(TvPart.SPEAKERS)
            drawRoundRect(sColor, p(56f, 168f), s(218f, 22f), CornerRadius(5f * scale))
            drawCircle(Ink, 7f * scale, p(85f, 179f))
            drawCircle(Ink, 7f * scale, p(245f, 179f))
        }
    }
}
