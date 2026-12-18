package com.fexed.spacecadetpinball.ui.game

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.fexed.spacecadetpinball.ui.base.Arcade

val CabinetTop = Color(0xFF14102B)
val CabinetBottom = Color(0xFF05040E)
val PlateTop = Color(0xFF1F1B45)
val PlateBottom = Color(0xFF0D0B22)
val Pinstripe = Color(0x0AFFFFFF)
val BezelMetal = Color(0xFF2A2748)
val LedOff = Color(0xFF2B2850)
val Rivet = Color(0xFF3C3868)
val Screw = Color(0xFF58538A)
val ChasePattern = listOf(Arcade.Cyan, Arcade.Magenta, Arcade.Amber)
val GlowWidth = 4.dp
val EdgeInset = 5.dp
val EdgeRadius = 18.dp
val PinstripeSpacing = 6.dp
val LedSpacing = 14.dp
val LedRadius = 2.5.dp
val RivetRadius = 2.dp
val RivetSpacing = 48.dp
val PlateInset = 6.dp
val PlateRadius = 12.dp
val ScrewRadius = 3.5.dp
val ScrewMargin = 14.dp

const val LED_STEP_MS = 160L
const val LED_CHASE_PERIOD = 8
const val LED_CHASE_LENGTH = 3

 inline fun forEachPointOnRing(ring: Rect, spacing: Float, action: (Offset) -> Unit) {
    val horizontal = (ring.width / spacing).toInt().coerceAtLeast(1)
    val vertical = (ring.height / spacing).toInt().coerceAtLeast(1)
    for (i in 0 until horizontal) action(Offset(ring.left + ring.width * i / horizontal, ring.top))
    for (i in 0 until vertical) action(Offset(ring.right, ring.top + ring.height * i / vertical))
    for (i in 0 until horizontal) action(
        Offset(
            ring.right - ring.width * i / horizontal,
            ring.bottom
        )
    )
    for (i in 0 until vertical) action(Offset(ring.left, ring.bottom - ring.height * i / vertical))
}
