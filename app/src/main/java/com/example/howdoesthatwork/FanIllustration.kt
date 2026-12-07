package com.example.howdoesthatwork

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

// Shared positions for the assembled thumbnail and interactive teardown.
private data class FanPlacement(val part: FanPart, val center: Offset, val zoom: Float)
private val fanCenter = Offset(145f, 120f)
private val fanPlacements = listOf(
    FanPlacement(FanPart.FRAME, fanCenter, 1.65f),
    FanPlacement(FanPart.CABLE, Offset(273f, 205f), .75f),
    FanPlacement(FanPart.BLADES, fanCenter, 1.32f),
    FanPlacement(FanPart.BEARING, fanCenter, .60f),
    FanPlacement(FanPart.HUB, fanCenter, .72f),
)

private fun bladePath() = Path().apply {
    moveTo(0f, -7f); cubicTo(18f, -37f, 51f, -31f, 55f, -12f)
    cubicTo(60f, 8f, 30f, 22f, 5f, 12f); close()
}

private fun framePath() = Path().apply {
    fillType = androidx.compose.ui.graphics.PathFillType.EvenOdd
    addRoundRect(androidx.compose.ui.geometry.RoundRect(
        androidx.compose.ui.geometry.Rect(-58f, -58f, 58f, 58f), CornerRadius(12f)))
    addOval(androidx.compose.ui.geometry.Rect(-46f, -46f, 46f, 46f))
    for (x in listOf(-47f, 47f)) for (y in listOf(-47f, 47f))
        addOval(androidx.compose.ui.geometry.Rect(x-4f, y-4f, x+4f, y+4f))
}

private fun Path.hit(x: Float, y: Float): Boolean {
    val region = android.graphics.Region()
    region.setPath(asAndroidPath(), android.graphics.Region(-100, -100, 101, 101))
    return region.contains(kotlin.math.floor(x).toInt(), kotlin.math.floor(y).toInt())
}

private fun FanPlacement.hit(point: Offset): Boolean {
    val x = (point.x - center.x) / zoom
    val y = (point.y - center.y) / zoom
    val r = kotlin.math.sqrt(x*x + y*y)
    return when (part) {
        FanPart.FRAME -> framePath().hit(x, y)
        FanPart.HUB -> r <= 52f
        FanPart.BEARING -> r in 13f..57f
        FanPart.BLADES -> r <= 12f || (0..3).any { i ->
            val a = Math.toRadians((35 + i * 90).toDouble())
            bladePath().hit((x * kotlin.math.cos(a) + y * kotlin.math.sin(a)).toFloat(),
                (-x * kotlin.math.sin(a) + y * kotlin.math.cos(a)).toFloat())
        }
        FanPart.CABLE -> {
            // Connector and the narrow curved wire bundle, with touch tolerance.
            if (x in 8f..60f && y in 3f..42f) true else (0..40).any { i ->
                val t = i / 40f; val u = 1f - t
                val wx = -56f*u*u*u - 36f*u*u*t - 96f*u*t*t + 17f*t*t*t
                val wy = -28f*u*u*u - 84f*u*u*t + 66f*u*t*t + 22f*t*t*t
                (x-wx)*(x-wx) + (y-wy)*(y-wy) <= 13f*13f
            }
        }
    }
}

@Composable
fun FanIllustration(
    modifier: Modifier = Modifier,
    parts: Set<FanPart> = FanPart.entries.toSet(),
    rings: Boolean = true,
    highlighted: FanPart? = null,
    complete: Boolean = false,
    interactive: Boolean = false,
    onPartClick: (FanPart) -> Unit = {},
) {
    val click = rememberUpdatedState(onPartClick)
    val touch = if (interactive) modifier.pointerInput(parts, highlighted) {
        detectTapGestures { tap ->
            val factor = minOf(size.width / 330f, size.height / 250f)
            if (factor > 0f) {
                val x = (tap.x - (size.width - 330f * factor) / 2f) / factor
                val y = (tap.y - (size.height - 250f * factor) / 2f) / factor
                // Frontmost visible component wins; the hub covers the bearing.
                fanPlacements.asReversed().firstOrNull { placement ->
                    placement.part in parts && placement.hit(Offset(x, y)) &&
                        !(placement.part == FanPart.BEARING && FanPart.HUB in parts && highlighted != FanPart.BEARING) &&
                        !(placement.part == FanPart.HUB && highlighted == FanPart.BEARING)
                }?.let { click.value(it.part) }
            }
        }
    } else modifier
    Canvas(touch.semantics { contentDescription = if (parts.isEmpty()) "All fan components removed"
        else "Cooling fan: " + parts.joinToString { it.title } }) {
        val factor = minOf(size.width / 330f, size.height / 250f)
        if (factor <= 0f) return@Canvas
        translate((size.width - 330f * factor) / 2f, (size.height - 250f * factor) / 2f) {
            scale(factor, factor, pivot = Offset.Zero) {
                if (rings) {
                    drawOval(Line, Offset(5f, 8f), Size(320f, 234f), style = Stroke(1f))
                    drawOval(Line, Offset(17f, 20f), Size(296f, 210f), style = Stroke(1f))
                }
                if (parts.isEmpty() || complete) {
                    drawCircle(DarkGreen, 35f, Offset(165f, 112f))
                    drawLine(Color.White, Offset(147f, 112f), Offset(160f, 125f), 7f, StrokeCap.Round)
                    drawLine(Color.White, Offset(160f, 125f), Offset(185f, 100f), 7f, StrokeCap.Round)
                } else if (!interactive && parts.size == 1) {
                    drawFanPart(parts.first(), Offset(165f, 125f), 1.65f)
                } else {
                    // No component moves when another is removed. The bearing is
                    // normally hidden under the hub; selecting its card shows a cutaway.
                    val cutaway = highlighted == FanPart.BEARING && FanPart.HUB in parts
                    fanPlacements.filter { it.part in parts }.forEach { placement ->
                        val part = placement.part
                        if (part == FanPart.BEARING && FanPart.HUB in parts && !cutaway) return@forEach
                        if (part == FanPart.HUB && cutaway) {
                            drawCircle(Gold, 52f * placement.zoom, placement.center, style = Stroke(2f, pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(5f, 4f))))
                        } else {
                            drawFanPart(part, placement.center, placement.zoom, highlighted == part)
                        }
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawFanPart(part: FanPart, center: Offset, zoom: Float, selected: Boolean = false) {
    translate(center.x, center.y) {
        scale(zoom, zoom, pivot = Offset.Zero) {
            when (part) {
                FanPart.FRAME -> {
                    val frame = framePath()
                    drawPath(frame, Green)
                    if (selected) drawPath(frame, Color.White, style = Stroke(2.5f))
                }
                FanPart.BLADES -> {
                    repeat(4) { i -> rotate(35f + i * 90f, Offset.Zero) {
                        val blade = bladePath()
                        drawPath(blade, Red)
                        if (selected) drawPath(blade, Color.White, style = Stroke(2.5f))
                    } }
                    drawCircle(Red, 12f, Offset.Zero)
                }
                FanPart.HUB -> {
                    drawCircle(Color(0xFF9B7420), 52f, Offset.Zero)
                    drawCircle(Gold, 47f, Offset.Zero)
                    drawCircle(Color(0xFFF8D85B), 32f, Offset.Zero)
                    drawCircle(Color(0xFFFFECA2), 8f, Offset(-12f, -13f))
                    if (selected) drawCircle(Color.White, 49f, Offset.Zero, style = Stroke(3f))
                }
                FanPart.BEARING -> {
                    drawCircle(part.accent, 52f, Offset.Zero, style = Stroke(10f))
                    if (selected) drawCircle(Color.White, 52f, Offset.Zero, style = Stroke(3f))
                    drawCircle(Color(0xFF9CAAC5), 22f, Offset.Zero, style = Stroke(9f))
                    repeat(8) { i -> rotate(i * 45f, Offset.Zero) {
                        drawCircle(Color(0xFFB9C8E0), 7f, Offset(36f, 0f))
                    } }
                }
                FanPart.CABLE -> {
                    listOf(Color(0xFFCF5148), Ink, Gold).forEachIndexed { i, color ->
                        val dy = (i - 1) * 7f
                        val wire = Path().apply {
                            moveTo(-56f, -28f + dy); cubicTo(-12f, -28f + dy, -32f, 22f + dy, 17f, 22f + dy)
                        }
                        if (selected) drawPath(wire, Color.White, style = Stroke(8f, cap = StrokeCap.Round))
                        drawPath(wire, color, style = Stroke(4f, cap = StrokeCap.Round))
                    }
                    drawRoundRect(part.accent, Offset(13f, 8f), Size(42f, 29f), CornerRadius(4f))
                    if (selected) drawRoundRect(Color.White, Offset(13f, 8f), Size(42f, 29f), CornerRadius(4f), style = Stroke(3f))
                    repeat(3) { drawRoundRect(Color(0xFFDDE2D9), Offset(42f, 12f + it * 7f), Size(9f, 4f), CornerRadius(1f)) }
                }
            }
        }
    }
}
