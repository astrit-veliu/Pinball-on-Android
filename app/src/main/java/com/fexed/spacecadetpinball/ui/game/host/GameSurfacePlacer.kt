package com.fexed.spacecadetpinball.ui.game.host

import android.view.SurfaceView
import android.view.ViewGroup
import android.widget.RelativeLayout
import androidx.compose.ui.geometry.Rect
import kotlin.math.roundToInt


class GameSurfacePlacer(private val container: ViewGroup) {

    fun place(playfield: Rect, boardFraction: Float) {
        val surface = (0 until container.childCount)
            .map(container::getChildAt)
            .firstOrNull { it is SurfaceView }
            ?: return

        val fill = playfield.isEmpty
        val surfaceWidth = playfield.width / boardFraction.coerceIn(MIN_FRACTION, 1f)
        val width = if (fill) ViewGroup.LayoutParams.MATCH_PARENT else surfaceWidth.roundToInt()
        val height = if (fill) ViewGroup.LayoutParams.MATCH_PARENT else playfield.height.roundToInt()
        val left = if (fill) 0 else playfield.left.roundToInt()
        val top = if (fill) 0 else playfield.top.roundToInt()
        val overflow = if (fill) 0 else (container.width - left - width).coerceAtMost(0)

        val current = surface.layoutParams as? RelativeLayout.LayoutParams
        if (current != null && current.width == width && current.height == height &&
            current.leftMargin == left && current.topMargin == top && current.rightMargin == overflow
        ) {
            return
        }
        surface.layoutParams = RelativeLayout.LayoutParams(width, height).apply {
            leftMargin = left
            topMargin = top
            rightMargin = overflow
        }
    }

    private companion object {

        const val MIN_FRACTION = 0.2f
    }
}
