package com.example.howdoesthatwork

import androidx.compose.ui.graphics.Color

val Paper = Color(0xFFF8F9F3)
val Ink = Color(0xFF202820)
val Muted = Color(0xFF69736B)
val Green = Color(0xFF2C806A)
val DarkGreen = Color(0xFF206757)
val Red = Color(0xFFD53F40)
val Gold = Color(0xFFE9B91F)
val Mint = Color(0xFFE6F0EB)
val Pink = Color(0xFFF9E8E7)
val Cream = Color(0xFFFCF5D8)
val Line = Color(0xFFDDE2D9)
val Stage = Color(0xFFEDF0E8)

// Educational content for the five independently selectable fan components.
enum class FanPart(val title: String, val category: String, val accent: Color,
                   val tint: Color, val description: String, val importance: String) {
    FRAME("Frame", "Structure", Green, Mint,
        "The frame holds the components together and keeps them in place. It also protects the fan from minor outside damage.",
        "Without support, the moving parts could not stay aligned."),
    BLADES("Blades", "Air movement", Red, Pink,
        "The blades move air through the fan. The airflow helps remove heat from objects in front of the fan, cooling down people or computer components.",
        "Their curved shape turns rotation into a steady stream of air."),
    HUB("Motor Hub", "Power", Gold, Cream,
        "The center of the fan has the motor hub that powers the fan’s rotation. It converts electricity into mechanical motion, spinning the blades to generate the airflow.",
        "This is where electrical energy becomes movement."),
    BEARING("Bearing", "Smooth rotation", Color(0xFF5870B8), Color(0xFFE8EDF9),
        "The bearing supports the rotating shaft and lets it spin with low friction.",
        "It keeps the blades centered so the motor can turn smoothly with less wear."),
    CABLE("Power Cable", "Electrical supply", Color(0xFF57625B), Color(0xFFE7EBE8),
        "The cable carries electricity from the computer’s fan connector to the motor electronics.",
        "Without electrical power, the motor cannot spin the blades.")
}
