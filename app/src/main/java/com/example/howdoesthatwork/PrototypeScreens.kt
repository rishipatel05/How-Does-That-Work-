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
import androidx.compose.runtime.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.text.TextStyle
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.material3.Text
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
private fun Intro(label: String, title: String, description: String) {
    Column(Modifier.padding(horizontal = 24.dp, vertical = 20.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Eyebrow(label); Headline(title); Copy(description)
    }
}
@Composable
private fun FanCard(onClick: () -> Unit = {}) {
    Row(Modifier.fillMaxWidth().background(Mint, RoundedCornerShape(8.dp)).clickable(onClick = onClick).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        FanIllustration(Modifier.size(92.dp), rings = false)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Eyebrow("Everyday tech"); Headline("Cooling Fan", 23); Copy("3 parts · About 2 min")
        }
        Text("›", color = Green, fontSize = 28.sp)
    }
}

@Composable
fun CategoryDropdown(
    title: String,
    items: List<Pair<String, () -> Unit>>
) {
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .background(Color.White, RoundedCornerShape(12.dp))
            .border(1.dp, Line, RoundedCornerShape(12.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                modifier = Modifier.weight(1f),
                color = Ink, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold

            )

            Text(
                text = if (expanded) "⌄" else "›",
                color = Ink
            )
        }

        AnimatedVisibility(visible = expanded) {
            Column {
                items.forEach { item ->
                    TextButton(
                        onClick = item.second,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = item.first,
                            modifier = Modifier.fillMaxWidth(),
                            color = Ink
                        )
                    }
                }
            }
        }
    }
}
@Composable
fun HomeScreen(modifier: Modifier = Modifier, searchResults: Boolean = false,
    onSearch: (String) -> Unit = {}, onCamera: () -> Unit = {}, onObject: () -> Unit = {},
    onPc: () -> Unit = {}, onTv: () -> Unit = {}, onClear: () -> Unit = {}) {
    Screen(modifier) {
        var searchQuery by remember { mutableStateOf("") }
        val searchableObjects = listOf(
            "Cooling Fan" to "fan",
            "Desktop PC" to "pc",
            "Smart TV" to "tv"
        )
        val suggestions = searchableObjects.filter {
            it.first.contains(searchQuery.trim(), ignoreCase = true)
        }

        Header(home = true)
        Intro("Look closer", "Everything makes sense once you take it apart.", "Explore the everyday objects around you, one part at a time.")
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        if (searchQuery.isNotEmpty()) Green else Line,
                        RoundedCornerShape(5.dp)
                    )
                    .background(Color.White, RoundedCornerShape(5.dp))
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BasicTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    textStyle = TextStyle(
                        color = Ink,
                        fontSize = 14.sp
                    ),
                    decorationBox = { innerTextField ->
                        Box {
                            if (searchQuery.isEmpty()) {
                                Text("⌕  Search an object", color = Muted)
                            }
                            innerTextField()
                        }
                    }
                )

                TextButton(onClick = onCamera) {
                    Text("Camera", color = Green)
                }
            }

            // Dropdown suggestions
            if (searchQuery.isNotBlank()) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .background(Color.White, RoundedCornerShape(5.dp))
                        .border(1.dp, Line, RoundedCornerShape(5.dp))
                ) {
                    if (suggestions.isEmpty()) {
                        Text(
                            "No objects found",
                            color = Muted,
                            modifier = Modifier.padding(16.dp)
                        )
                    } else {
                        suggestions.forEach { item ->
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        searchQuery = ""
                                        onSearch(item.second)
                                    }
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("⌕", color = Green)
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    item.first,
                                    color = Ink,
                                    modifier = Modifier.weight(1f)
                                )
                                Text("›", color = Green)
                            }
                        }
                    }
                }


                TextButton(
                    onClick = {
                        if (searchQuery.isNotBlank()) {
                            onSearch(searchQuery)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        "Generate a guide for “$searchQuery” with Gemini  →",
                        color = Green,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            Intro("", "Popular Items", "Choose to disassemble one of our most popular mechanisms.")


            FanCard(onObject)

            PcSuggestionCard(onClick = onPc)
            TvSuggestionCard(onClick = onTv)

            //Categories
            Intro("", "Categories", "Select an item to dismantle from our array of mechanisms.")

            CategoryDropdown(
                title = "Electronics",
                items = listOf(
                    "Desktop PC" to onPc,
                    "Smart TV" to onTv,
                    "Coming Soon!" to onObject
                )
            )

            CategoryDropdown(
                title = "Stationary",
                items = listOf(
                    "Coming Soon!" to onObject,
                    "Coming Soon!" to onObject,
                    "Coming Soon!" to onObject
                )
            )
            CategoryDropdown(
                title = "Others",
                items = listOf(
                    "Cooling Fan" to onObject,
                    "Coming Soon!" to onObject,
                    "Coming Soon!" to onObject
                )
            )

            if (searchResults) Link("Back to exploring", onClear)
            Spacer(Modifier.height(64.dp)); HorizontalDivider(color = Line)
            Copy("A small guide to the big ideas hidden in ordinary things.")
            Spacer(Modifier.height(20.dp))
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
