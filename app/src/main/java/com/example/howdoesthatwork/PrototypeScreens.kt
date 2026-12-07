package com.example.howdoesthatwork

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.howdoesthatwork.ui.theme.HowDoesThatWorkTheme

// Callbacks are intentionally empty by default; screens can be wired independently later.
@Composable
private fun Eyebrow(text: String, color: Color = Green) {
    Text(text.uppercase(), color = color, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
}
@Composable
private fun Headline(text: String, size: Int = 34) {
    Text(text, color = Ink, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold,
        fontSize = size.sp, lineHeight = (size + 3).sp)
}
@Composable
private fun Copy(text: String) { Text(text, color = Muted, fontSize = 15.sp, lineHeight = 21.sp) }
@Composable
private fun Header(home: Boolean = false, progress: String? = null, onBack: () -> Unit = {}) {
    Row(Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        if (home) Text("◉", color = Green, fontSize = 28.sp, modifier = Modifier.width(48.dp), textAlign = TextAlign.Center)
        else TextButton(onClick = onBack, modifier = Modifier.width(48.dp), contentPadding = PaddingValues(0.dp)) { Text("←", color = Ink, fontSize = 24.sp) }
        Text("HOW DOES THAT WORK?", Modifier.weight(1f), color = Ink, fontSize = 10.sp,
            letterSpacing = 1.4.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        if (progress != null) Box(Modifier.background(Line, RoundedCornerShape(40.dp)).padding(horizontal = 10.dp, vertical = 7.dp)) {
            Text(progress, color = Ink, fontSize = 10.sp, lineHeight = 12.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
        } else Spacer(Modifier.width(48.dp))
    }
    HorizontalDivider(color = Line)
}
@Composable
private fun Action(text: String, color: Color = DarkGreen, onClick: () -> Unit = {}) {
    Button(onClick = onClick, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
        shape = RoundedCornerShape(5.dp), colors = ButtonDefaults.buttonColors(containerColor = color,
            contentColor = if (color == Gold) Ink else Color.White)) { Text(text, fontWeight = FontWeight.Bold) }
}
@Composable
private fun Link(text: String, onClick: () -> Unit = {}) {
    TextButton(onClick = onClick, modifier = Modifier.fillMaxWidth()) { Text(text, color = Green, fontWeight = FontWeight.SemiBold) }
}
@Composable
private fun Screen(modifier: Modifier = Modifier, background: Color = Paper, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxSize().background(background).verticalScroll(rememberScrollState()), content = content)
}
@Composable
private fun Intro(label: String, title: String, description: String, compact: Boolean = false) {
    Column(
        Modifier.padding(
            horizontal = if (compact) 18.dp else 24.dp,
            vertical = if (compact) 12.dp else 20.dp
        ),
        verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 7.dp)
    ) {
        Eyebrow(label)
        Headline(title, size = if (compact) 28 else 34)
        Copy(description)
    }
}
@Composable
private fun FanCard(compact: Boolean = false, onClick: () -> Unit = {}) {
    Row(
        Modifier.fillMaxWidth().background(Mint, RoundedCornerShape(8.dp)).clickable(onClick = onClick)
            .padding(if (compact) 10.dp else 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (compact) 10.dp else 12.dp)
    ) {
        FanIllustration(Modifier.size(if (compact) 76.dp else 92.dp), rings = false)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Eyebrow("Everyday tech")
            Headline("Cooling Fan", if (compact) 21 else 23)
            Copy("3 parts · About 2 min")
        }
        Text("›", color = Green, fontSize = 28.sp)
    }
}
@Composable
fun HomeScreen(modifier: Modifier = Modifier, searchResults: Boolean = false,
    onSearch: () -> Unit = {}, onCamera: () -> Unit = {}, onObject: () -> Unit = {},
    onPc: () -> Unit = {}, onTv: () -> Unit = {}, onClear: () -> Unit = {}) {
    Screen(modifier) {
        Header(home = true)
        BoxWithConstraints {
            val compactSpacing = maxHeight < 850.dp || maxWidth < 380.dp
            Column {
                Intro(
                    "Look closer",
                    "Everything makes sense once you take it apart.",
                    "Explore the everyday objects around you, one part at a time.",
                    compact = compactSpacing
                )
                Column(
                    Modifier.padding(horizontal = if (compactSpacing) 18.dp else 24.dp),
                    verticalArrangement = Arrangement.spacedBy(if (compactSpacing) 10.dp else 14.dp)
                ) {
                    Row(
                        Modifier.fillMaxWidth()
                            .border(1.dp, if (searchResults) Green else Line, RoundedCornerShape(5.dp))
                            .background(Color.White, RoundedCornerShape(5.dp)),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = onSearch, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 12.dp)) {
                            Text(if (searchResults) "⌕  Cooling fan, Desktop PC, Smart TV" else "⌕  Search an object", color = Muted, modifier = Modifier.fillMaxWidth())
                        }
                        TextButton(onClick = onCamera, contentPadding = PaddingValues(horizontal = 12.dp)) { Text("Camera", color = Green) }
                    }
                    if (!searchResults) {
                        Eyebrow("Start here")
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.weight(1f)) { Headline("Popular today", if (compactSpacing) 24 else 27) }
                            Eyebrow("03 objects", Muted)
                        }
                    }
                    FanCard(compact = compactSpacing, onClick = onObject)
                    PcSuggestionCard(compact = compactSpacing, onClick = onPc)
                    TvSuggestionCard(compact = compactSpacing, onClick = onTv)
                    if (searchResults) Link("Back to exploring", onClear)
                    Spacer(Modifier.height(if (compactSpacing) 16.dp else 36.dp))
                    HorizontalDivider(color = Line)
                    Copy("A small guide to the big ideas hidden in ordinary things.")
                    Spacer(Modifier.height(if (compactSpacing) 12.dp else 20.dp))
                }
            }
        }
    }
}
@Composable
fun ScannerScreen(detected: Boolean = false, onBack: () -> Unit = {}, onExplore: () -> Unit = {}) {
    Screen {
        Header(onBack = onBack)
        Intro("Look closer", if (detected) "Cooling fan identified" else "Scan an object",
            if (detected) "A familiar object. A closer look inside." else "Point your camera at an everyday object.")
        Column(Modifier.padding(horizontal = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.fillMaxWidth().height(260.dp).background(Mint, RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
                FanIllustration(Modifier.fillMaxSize().padding(24.dp), rings = false)
                Box(Modifier.fillMaxSize().padding(18.dp).border(2.dp, Green, RoundedCornerShape(8.dp)))
                Text(if (detected) "✓ Fan detected" else "Scanning…", Modifier.align(Alignment.BottomCenter).padding(12.dp).background(Color.White, RoundedCornerShape(20.dp)).padding(horizontal = 18.dp, vertical = 5.dp), color = Green)
            }
            Copy("Demo scan · Cooling fan sample")
            if (detected) Column(Modifier.fillMaxWidth().border(1.dp, Line, RoundedCornerShape(8.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Eyebrow("Suggested guide"); Headline("Cooling Fan", 26); Copy("3 parts · About 2 min"); Action("Explore disassembly →", onClick = onExplore)
            } else { Headline("Looking for a match…", 24); Copy("Keep the object inside the guide. Your suggestion will appear here.") }
        }
    }
}
@Composable
private fun FanStage(label: String, parts: Set<FanPart>, complete: Boolean = false) {
    Column(Modifier.fillMaxWidth().background(Stage).padding(16.dp)) {
        Eyebrow(label, Muted)
        FanIllustration(Modifier.fillMaxWidth().height(290.dp), parts, complete = complete)
    }
}
@Composable
fun DisassemblyScreen(parts: Set<FanPart> = FanPart.entries.toSet(), onBack: () -> Unit = {}) {
    Screen {
        Header(progress = "${3-parts.size} of 3\nparts removed", onBack = onBack)
        Intro("Cooling system", "Cooling Fan", "Tap a visible part to explore what it does.")
        FanStage("${parts.size} ${if (parts.size == 1) "part" else "parts"} remaining", parts)
        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Eyebrow("Choose any visible part", Muted)
            Text("Tap a part to explore!", color = DarkGreen, fontWeight = FontWeight.SemiBold)
            // TODO: hit testing and part selection; the illustration is static for now.
        }
    }
}
@Composable
fun PartDetailScreen(part: FanPart, removedCount: Int = 0, onBack: () -> Unit = {}, onRemove: () -> Unit = {}) {
    Screen(background = part.tint) {
        Header(progress = "$removedCount of 3\nparts removed", onBack = onBack)
        Box(Modifier.fillMaxWidth().height(285.dp)) {
            FanIllustration(Modifier.fillMaxSize().padding(16.dp), setOf(part), highlighted = part)
            Text("●  ${part.category.uppercase()}", Modifier.align(Alignment.BottomEnd).padding(12.dp).background(Color.White, RoundedCornerShape(20.dp)).padding(8.dp), color = Ink, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        Column(Modifier.fillMaxWidth().background(Paper, RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)).padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Eyebrow("What it does", if (part == FanPart.HUB) DarkGreen else part.accent); Headline(part.title); Copy(part.description)
            Row(Modifier.fillMaxWidth().background(part.tint)) {
                Box(Modifier.width(4.dp).height(90.dp).background(part.accent))
                Column(Modifier.weight(1f).padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) { Eyebrow("Why it matters", if (part == FanPart.HUB) DarkGreen else part.accent); Copy(part.importance) }
            }
            Action("Remove ${part.title.lowercase()}  ›", part.accent, onRemove)
        }
    }
}
@Composable
private fun Legend(assembly: Boolean = false) {
    val parts = if (assembly) listOf(FanPart.HUB, FanPart.BLADES, FanPart.FRAME) else FanPart.entries
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        parts.forEach { part -> Row(verticalAlignment = Alignment.CenterVertically) { Text("● ", color = part.accent); Text(part.title, color = Ink, fontSize = 12.sp) } }
    }
}
@Composable
fun CompletionScreen(onBack: () -> Unit = {}, onReassemble: () -> Unit = {}, onAgain: () -> Unit = {}) {
    Screen {
        Header(progress = "3 of 3\nparts removed", onBack = onBack)
        Intro("Exploration complete", "Now you know how it works.", "Three parts. One simple system for keeping things cool.")
        FanStage("All parts explored", emptySet(), complete = true)
        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) { Legend(); Action("Reassemble fan", onClick = onReassemble); Link("Explore again", onAgain) }
    }
}
@Composable
fun ReassemblyScreen(step: Int = 0, onBack: () -> Unit = {}, onNext: () -> Unit = {}, onPrevious: () -> Unit = {}) {
    // Preview-only step parameter; no state transitions are implemented.
    val index = step.coerceIn(0,3)
    val titles = listOf("Put it back together.", "The motor hub is in.", "The blades are back.", "Back together again.")
    val descriptions = listOf("Start at the center. Add the motor hub, then the blades and frame.", "Now add the blades around the hub. This is what moves the air.", "Add the frame to support and protect the moving parts.", "Motor hub, blades, and frame — one complete cooling system.")
    val labels = listOf("Ready to reassemble", "Motor hub added", "Motor hub + blades added", "All 3 parts reassembled")
    val actions = listOf("Add motor hub", "Add blades", "Add frame", "Back to home")
    Screen {
        Header(progress = "$index of 3\nparts added", onBack = onBack)
        Intro(if (index == 3) "Reassembly complete" else "Reassemble your fan", titles[index], descriptions[index])
        FanStage(labels[index], listOf(FanPart.HUB, FanPart.BLADES, FanPart.FRAME).take(index).toSet())
        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) { Legend(assembly = true); Action(actions[index], onClick = onNext); Link(if (index == 3) "Explore again" else "Previous step", onPrevious) }
    }
}

@Composable private fun PreviewTheme(content: @Composable () -> Unit) = HowDoesThatWorkTheme(false, false, content)
@Preview(name="Search results", widthDp=390, heightDp=844) @Composable private fun SearchPreview() = PreviewTheme { HomeScreen(searchResults=true) }
@Preview(name="Scanning", widthDp=390, heightDp=844) @Composable private fun ScanPreview() = PreviewTheme { ScannerScreen() }
@Preview(name="Identified", widthDp=390, heightDp=844) @Composable private fun DetectedPreview() = PreviewTheme { ScannerScreen(true) }
@Preview(name="Disassembly", widthDp=390, heightDp=844) @Composable private fun DisassemblyPreview() = PreviewTheme { DisassemblyScreen() }
@Preview(name="Partial disassembly", widthDp=390, heightDp=844) @Composable private fun PartialPreview() = PreviewTheme { DisassemblyScreen(setOf(FanPart.BLADES, FanPart.HUB)) }
@Preview(name="Frame", widthDp=390, heightDp=844) @Composable private fun FramePreview() = PreviewTheme { PartDetailScreen(FanPart.FRAME) }
@Preview(name="Blades", widthDp=390, heightDp=844) @Composable private fun BladesPreview() = PreviewTheme { PartDetailScreen(FanPart.BLADES,1) }
@Preview(name="Motor hub", widthDp=390, heightDp=844) @Composable private fun HubPreview() = PreviewTheme { PartDetailScreen(FanPart.HUB,2) }
@Preview(name="Exploration complete", widthDp=390, heightDp=844) @Composable private fun CompletePreview() = PreviewTheme { CompletionScreen() }
@Preview(name="Reassembly start", widthDp=390, heightDp=844) @Composable private fun AssemblyStartPreview() = PreviewTheme { ReassemblyScreen(0) }
@Preview(name="Motor hub added", widthDp=390, heightDp=844) @Composable private fun AssemblyHubPreview() = PreviewTheme { ReassemblyScreen(1) }
@Preview(name="Blades added", widthDp=390, heightDp=844) @Composable private fun AssemblyBladesPreview() = PreviewTheme { ReassemblyScreen(2) }
@Preview(name="Reassembled", widthDp=390, heightDp=844) @Composable private fun AssemblyCompletePreview() = PreviewTheme { ReassemblyScreen(3) }
