package com.fexed.spacecadetpinball.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp

/** Palette shared by the cabinet frame, the HUD and every screen. */
object Arcade {
    val Void = Color(0xFF07060F)
    val Cabinet = Color(0xFF110E26)
    val Panel = Color(0xFF171332)
    val PanelEdge = Color(0xFF2E2860)
    val Cyan = Color(0xFF00E5FF)
    val Magenta = Color(0xFFFF2BD6)
    val Amber = Color(0xFFFFB300)
    val Green = Color(0xFF39FF14)
    val Red = Color(0xFFFF3355)
    val Text = Color(0xFFE8E6FF)
    val TextDim = Color(0xFF8C86C8)
}

val ArcadeMono: FontFamily = FontFamily.Monospace

val PanelShape = RoundedCornerShape(10.dp)
