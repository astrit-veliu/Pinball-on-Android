package com.fexed.spacecadetpinball.ui.game.draw

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.unit.dp
import com.fexed.spacecadetpinball.ui.game.CabinetMetrics
import com.fexed.spacecadetpinball.ui.game.model.CabinetLayout
import com.fexed.spacecadetpinball.ui.theme.Arcade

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

fun DrawScope.drawPinstripes() {
    val step = PinstripeSpacing.toPx()
    var y = step
    while (y < size.height) {
        drawLine(color = Pinstripe, start = Offset(0f, y), end = Offset(size.width, y), strokeWidth = 1f)
        y += step
    }
}

fun DrawScope.drawRivets() {
    val step = RivetSpacing.toPx()
    val radius = RivetRadius.toPx()
    var x = step / 2f
    while (x < size.width) {
        var y = step / 2f
        while (y < size.height) {
            drawCircle(color = Rivet, radius = radius, center = Offset(x, y))
            y += step
        }
        x += step
    }
}

 fun DrawScope.drawPlate(plate: Rect, playfield: Rect) {
    if (plate.width <= 0f || plate.height <= 0f) return
    drawRect(
        brush = Brush.verticalGradient(colors = listOf(PlateTop, PlateBottom), startY = plate.top, endY = plate.bottom),
        topLeft = plate.topLeft,
        size = plate.size,
    )
    val inset = PlateInset.toPx()
    drawRoundRect(
        color = Arcade.PanelEdge,
        topLeft = plate.topLeft + Offset(inset, inset),
        size = Size(plate.width - inset * 2f, plate.height - inset * 2f),
        cornerRadius = CornerRadius(PlateRadius.toPx()),
        style = Stroke(width = 2.dp.toPx()),
    )

    val accent = Arcade.Magenta.copy(alpha = 0.85f)
    val width = 2.dp.toPx()
    when {
        plate.bottom <= playfield.top + 1f ->
            drawLine(accent, Offset(plate.left, plate.bottom), Offset(plate.right, plate.bottom), width)
        plate.top >= playfield.bottom - 1f ->
            drawLine(accent, Offset(plate.left, plate.top), Offset(plate.right, plate.top), width)
        plate.right <= playfield.left + 1f ->
            drawLine(accent, Offset(plate.right, plate.top), Offset(plate.right, plate.bottom), width)
        plate.left >= playfield.right - 1f ->
            drawLine(accent, Offset(plate.left, plate.top), Offset(plate.left, plate.bottom), width)
    }

    val radius = ScrewRadius.toPx()
    val margin = ScrewMargin.toPx()
    for (x in listOf(plate.left + margin, plate.right - margin)) {
        for (y in listOf(plate.top + margin, plate.bottom - margin)) {
            drawCircle(color = Screw, radius = radius, center = Offset(x, y))
            drawLine(
                color = Color(0xFF0B0A1C),
                start = Offset(x - radius * 0.7f, y - radius * 0.7f),
                end = Offset(x + radius * 0.7f, y + radius * 0.7f),
                strokeWidth = 1.dp.toPx(),
            )
        }
    }
}

fun DrawScope.drawScreenEdge() {
    val inset = EdgeInset.toPx()
    val corner = CornerRadius(EdgeRadius.toPx())
    drawRoundRect(
        color = Arcade.Magenta.copy(alpha = 0.75f),
        topLeft = Offset(inset, inset),
        size = Size(size.width - inset * 2f, size.height - inset * 2f),
        cornerRadius = corner,
        style = Stroke(width = 2.dp.toPx()),
    )
    drawRoundRect(
        color = Arcade.Cyan.copy(alpha = 0.35f),
        topLeft = Offset(inset * 2.2f, inset * 2.2f),
        size = Size(size.width - inset * 4.4f, size.height - inset * 4.4f),
        cornerRadius = corner,
        style = Stroke(width = 1.dp.toPx()),
    )
}

fun DrawScope.drawBezel(playfield: Rect, bezel: Float) {
    if (playfield.isEmpty) return
    clipRect(
        left = playfield.left,
        top = playfield.top,
        right = playfield.right,
        bottom = playfield.bottom,
        clipOp = ClipOp.Difference,
    ) {
        drawRect(
            color = BezelMetal,
            topLeft = playfield.topLeft - Offset(bezel / 2f, bezel / 2f),
            size = Size(playfield.width + bezel, playfield.height + bezel),
            style = Stroke(width = bezel),
        )
    }
    val glow = GlowWidth.toPx()
    listOf(glow to 0.18f, glow * 0.6f to 0.45f, glow * 0.3f to 1f).forEach { (width, alpha) ->
        drawRect(
            color = Arcade.Cyan.copy(alpha = alpha),
            topLeft = playfield.topLeft,
            size = playfield.size,
            style = Stroke(width = width),
        )
    }
}

fun Modifier.cabinetBackground(layout: CabinetLayout, showBorder: Boolean): Modifier = drawWithCache {
    val playfield = layout.playfield
    val surface = Brush.verticalGradient(colors = listOf(CabinetTop, CabinetBottom), endY = size.height)
    onDrawBehind {
        clipRect(
            left = playfield.left,
            top = playfield.top,
            right = playfield.right,
            bottom = playfield.bottom,
            clipOp = ClipOp.Difference,
        ) {
            drawRect(brush = surface)
            drawPinstripes()
            if (showBorder) drawRivets()
            layout.plates.forEach { plate -> drawPlate(plate = plate, playfield = playfield) }
            if (showBorder) drawScreenEdge()
        }
        drawBezel(playfield = playfield, bezel = (if (showBorder) CabinetMetrics.Bezel else CabinetMetrics.BezelSlim).toPx())
    }
}
