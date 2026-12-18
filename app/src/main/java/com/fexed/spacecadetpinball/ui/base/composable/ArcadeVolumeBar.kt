package com.fexed.spacecadetpinball.ui.base.composable

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.dp
import com.fexed.spacecadetpinball.ui.base.Arcade
import com.fexed.spacecadetpinball.ui.base.MAX_PERCENT
import com.fexed.spacecadetpinball.ui.base.VOLUME_SEGMENTS
import kotlin.math.roundToInt

@Composable
fun ArcadeVolumeBar(
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var widthPx by remember { mutableIntStateOf(0) }
    val currentOnChange by rememberUpdatedState(onValueChange)

    fun update(x: Float) {
        if (widthPx > 0) currentOnChange(((x / widthPx) * MAX_PERCENT).roundToInt().coerceIn(0, MAX_PERCENT))
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(36.dp)
            .onSizeChanged { widthPx = it.width }
            .pointerInput(Unit) { detectTapGestures { offset -> update(offset.x) } }
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragStart = { offset -> update(offset.x) },
                    onHorizontalDrag = { change, _ -> update(change.position.x) },
                )
            },
    ) {
        val gap = 3.dp.toPx()
        val segmentWidth = (size.width - gap * (VOLUME_SEGMENTS - 1)) / VOLUME_SEGMENTS
        val lit = (value.coerceIn(0, MAX_PERCENT) / MAX_PERCENT.toFloat() * VOLUME_SEGMENTS).roundToInt()
        for (index in 0 until VOLUME_SEGMENTS) {
            val fraction = index / (VOLUME_SEGMENTS - 1f)
            val color = when {
                fraction < 0.6f -> Arcade.Green
                fraction < 0.85f -> Arcade.Amber
                else -> Arcade.Red
            }
            drawRoundRect(
                color = if (index < lit) color else color.copy(alpha = 0.14f),
                topLeft = Offset(index * (segmentWidth + gap), 0f),
                size = Size(segmentWidth, size.height),
                cornerRadius = CornerRadius(2.dp.toPx()),
            )
        }
    }
}