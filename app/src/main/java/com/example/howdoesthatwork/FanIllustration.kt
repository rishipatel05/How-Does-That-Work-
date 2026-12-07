package com.example.howdoesthatwork

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

// Independent layers let future interaction code hide or highlight any part.
@Composable
fun FanIllustration(modifier: Modifier = Modifier,
    parts: Set<FanPart> = FanPart.entries.toSet(), rings: Boolean = true,
    highlighted: FanPart? = null, complete: Boolean = false) {
    Canvas(modifier.semantics { contentDescription = if (complete) "Exploration complete" else
        "Cooling fan: " + parts.joinToString { it.title } }) {
        val s = minOf(size.width / 320f, size.height / 270f)
        scale(s, s, pivot = center) {
            val x = center.x - 160f; val y = center.y - 135f
            fun pt(a: Float, b: Float) = Offset(x+a,y+b)
            if (rings) {
                drawOval(Line, pt(4f,8f), Size(312f,254f), style = Stroke(1f))
                drawOval(Line, pt(24f,26f), Size(272f,218f), style = Stroke(1f))
            }
            drawRoundRect(Paper, pt(52f,27f), Size(216f,216f), CornerRadius(23f))
            if (FanPart.FRAME in parts) {
                drawRoundRect(if (highlighted == FanPart.FRAME) Color(0xFF49B99B) else Green,
                    pt(52f,27f), Size(216f,216f), CornerRadius(23f))
                drawCircle(Paper, 80f, pt(160f,135f))
                for (a in listOf(73f,247f)) for (b in listOf(48f,222f)) drawCircle(Mint,7f,pt(a,b))
            }
            if (FanPart.BLADES in parts) {
                for (angle in listOf(35f,125f,215f,305f)) rotate(angle,pt(160f,135f)) {
                    drawOval(if (highlighted == FanPart.BLADES) Color(0xFFF66E69) else Red,
                        pt(159f,110f), Size(82f,50f))
                }
            }
            if (FanPart.HUB in parts) {
                drawCircle(Gold,35f,pt(160f,135f)); drawCircle(Color(0xFFF8D85B),24f,pt(160f,135f))
                drawCircle(Color(0xFFFFECA2),7f,pt(150f,125f))
            }
            if (parts.isEmpty()) drawCircle(Line, 80f,pt(160f,135f),style=Stroke(2f))
            if (complete) {
                drawCircle(DarkGreen,36f,pt(160f,135f))
                drawLine(Color.White,pt(142f,135f),pt(155f,147f),7f)
                drawLine(Color.White,pt(155f,147f),pt(180f,122f),7f)
            }
        }
    }
}
