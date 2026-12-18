package com.fexed.spacecadetpinball.ui.util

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
import com.fexed.spacecadetpinball.ui.base.Arcade
import com.fexed.spacecadetpinball.ui.game.BezelMetal
import com.fexed.spacecadetpinball.ui.game.CabinetMetrics
import com.fexed.spacecadetpinball.ui.game.EdgeInset
import com.fexed.spacecadetpinball.ui.game.EdgeRadius
import com.fexed.spacecadetpinball.ui.game.GlowWidth
import com.fexed.spacecadetpinball.ui.game.Pinstripe
import com.fexed.spacecadetpinball.ui.game.PinstripeSpacing
import com.fexed.spacecadetpinball.ui.game.PlateBottom
import com.fexed.spacecadetpinball.ui.game.PlateInset
import com.fexed.spacecadetpinball.ui.game.PlateRadius
import com.fexed.spacecadetpinball.ui.game.PlateTop
import com.fexed.spacecadetpinball.ui.game.Rivet
import com.fexed.spacecadetpinball.ui.game.RivetRadius
import com.fexed.spacecadetpinball.ui.game.RivetSpacing
import com.fexed.spacecadetpinball.ui.game.Screw
import com.fexed.spacecadetpinball.ui.game.ScrewMargin
import com.fexed.spacecadetpinball.ui.game.ScrewRadius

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

fun DrawScope.drawBezel(playfield: Rect) {
    if (playfield.isEmpty) return
    val bezel = CabinetMetrics.Bezel.toPx()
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