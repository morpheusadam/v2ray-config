package com.v2ray.ang.ui.dashboard

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * The dashboard's palette and type.
 *
 * Kept apart from the app's Material theme on purpose: this screen is a fixed dark
 * instrument panel, not a surface that follows the system light/dark setting. Every colour
 * here is absolute, so the screen looks the same whichever theme the rest of the app is in.
 */
object Securo {
    /** Page behind everything. Not pure black — cards need something to sit against. */
    val Background = Color(0xFF0D1210)

    /** Card fill. Barely lifted off the background; the border does the separating. */
    val Card = Color(0xFF1A211E)
    val CardBorder = Color(0x1AFFFFFF)

    /** Down / connected / healthy. */
    val Green = Color(0xFF4ADE94)

    /** Up. The second channel needs to be distinguishable at a glance, not just by label. */
    val Violet = Color(0xFF9B85FF)

    val Red = Color(0xFFFF5C74)

    val TextPrimary = Color(0xFFF2F5F2)
    val TextSecondary = Color(0xFF9AA5A0)

    /** Unfilled track on every gauge and meter. */
    val Track = Color(0xFF2C3632)

    val CardRadius = 20.dp
    val ScreenPadding = 16.dp
    val CardGap = 12.dp

    // No letter spacing anywhere: tracking pulls joined Persian and Arabic letters apart.
    val Headline = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold)
    val Title = TextStyle(fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
    val Body = TextStyle(fontSize = 14.sp)
    val Label = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Medium)

    /** The large readouts. Tabular so a changing number does not jitter its own width. */
    val Readout = TextStyle(fontSize = 38.sp, fontWeight = FontWeight.Bold, fontFeatureSettings = "tnum")
    val ReadoutSmall = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold, fontFeatureSettings = "tnum")
    val Unit = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium)
}
