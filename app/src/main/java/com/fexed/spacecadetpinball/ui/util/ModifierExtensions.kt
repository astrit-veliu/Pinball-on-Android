package com.fexed.spacecadetpinball.ui.util

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.fexed.spacecadetpinball.domain.GameKey
import com.fexed.spacecadetpinball.ui.game.GameViewModel
import com.fexed.spacecadetpinball.ui.base.Arcade
import com.fexed.spacecadetpinball.ui.base.PanelShape
import com.fexed.spacecadetpinball.ui.game.CabinetBottom
import com.fexed.spacecadetpinball.ui.game.CabinetTop
import com.fexed.spacecadetpinball.ui.game.model.CabinetLayout


@Composable
internal fun Modifier.holdKey(
    key: GameKey,
    viewModel: GameViewModel,
    onHeldChange: (Boolean) -> Unit = {},
): Modifier {
    val currentOnHeldChange by rememberUpdatedState(onHeldChange)
    return pointerInput(key, viewModel) {
        awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false)
            viewModel.press(key)
            currentOnHeldChange(true)
            try {
                waitForUpOrCancellation()
            } finally {
                viewModel.release(key)
                currentOnHeldChange(false)
            }
        }
    }
}

fun Modifier.arcadeBackdrop(): Modifier = drawWithCache {
    val sky = Brush.verticalGradient(colors = listOf(Arcade.Void, Arcade.Cabinet), endY = size.height)
    val horizon = size.height * 0.64f
    val floorGlow = Brush.verticalGradient(
        colors = listOf(Color.Transparent, Arcade.Magenta.copy(alpha = 0.22f)),
        startY = horizon,
        endY = size.height,
    )
    onDrawBehind {
        drawRect(brush = sky)
        drawRect(brush = floorGlow, topLeft = Offset(0f, horizon), size = Size(size.width, size.height - horizon))

        val grid = Arcade.Magenta.copy(alpha = 0.32f)
        val line = 1.dp.toPx()
        val step = 6.dp.toPx()
        var index = 1
        var y = horizon
        while (y < size.height) {
            y = horizon + index * index * step
            drawLine(color = grid, start = Offset(0f, y), end = Offset(size.width, y), strokeWidth = line)
            index++
        }
        val vanishing = size.width / 2f
        for (spoke in -10..10) {
            drawLine(
                color = grid,
                start = Offset(vanishing + spoke * size.width / 40f, horizon),
                end = Offset(vanishing + spoke * size.width / 5f, size.height),
                strokeWidth = line,
            )
        }

        val scan = Color.Black.copy(alpha = 0.16f)
        var scanY = 0f
        while (scanY < size.height) {
            drawLine(color = scan, start = Offset(0f, scanY), end = Offset(size.width, scanY), strokeWidth = line)
            scanY += 3.dp.toPx()
        }
    }
}

fun Modifier.arcadePanel(accent: Color = Arcade.Cyan): Modifier = this
    .drawBehind {
        drawRoundRect(
            color = accent.copy(alpha = 0.14f),
            cornerRadius = CornerRadius(12.dp.toPx()),
            style = Stroke(width = 8.dp.toPx()),
        )
    }
    .clip(PanelShape)
    .background(Brush.verticalGradient(listOf(Arcade.Panel, Arcade.Cabinet)))
    .border(width = 2.dp, color = accent.copy(alpha = 0.85f), shape = PanelShape)

fun Modifier.cabinetBackground(layout: CabinetLayout): Modifier = drawWithCache {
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
            drawRivets()
            layout.plates.forEach { plate -> drawPlate(plate = plate, playfield = playfield) }
            drawScreenEdge()
        }
        drawBezel(playfield)
    }
}