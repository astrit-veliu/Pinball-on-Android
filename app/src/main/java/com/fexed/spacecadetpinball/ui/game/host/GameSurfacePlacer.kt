package com.fexed.spacecadetpinball.ui.game.host

import android.view.SurfaceView
import android.view.ViewGroup
import android.widget.RelativeLayout
import androidx.compose.ui.geometry.Rect
import kotlin.math.roundToInt
import org.libsdl.app.SDLActivity

class GameSurfacePlacer(private val container: ViewGroup) {

    fun place(playfield: Rect, boardFraction: Float) {
        val surface = (0 until container.childCount)
            .map(container::getChildAt)
            .firstOrNull { it is SurfaceView }
            ?: return

        val fill = playfield.isEmpty
        val fraction = boardFraction.coerceIn(MIN_FRACTION, 1f)
        val left = if (fill) 0 else playfield.left.roundToInt()
        val top = if (fill) 0 else playfield.top.roundToInt()
        val height = if (fill) ViewGroup.LayoutParams.MATCH_PARENT else playfield.height.roundToInt()

        // the game draws table and sidebar side by side, so the surface is made wide enough to hold
        // both and the sidebar falls under the cabinet; when that would run past the screen edge the
        // surface keeps the table's size and SDL is told the wider window size instead
        val fullWidth = (playfield.width / fraction).roundToInt()
        val overflows = !fill && left + fullWidth > container.width
        val width = when {
            fill -> ViewGroup.LayoutParams.MATCH_PARENT
            overflows -> playfield.width.roundToInt()
            else -> fullWidth
        }
        val scaleChanged = SDLActivity.setSurfaceWidthScale(if (overflows) 1f / fraction else 1f)

        val current = surface.layoutParams as? RelativeLayout.LayoutParams
        val sameLayout = current != null && current.width == width && current.height == height &&
            current.leftMargin == left && current.topMargin == top
        if (sameLayout) {
            if (scaleChanged) SDLActivity.reapplySurfaceWidthScale()
            return
        }
        surface.layoutParams = RelativeLayout.LayoutParams(width, height).apply {
            leftMargin = left
            topMargin = top
        }
    }

    private companion object {
        const val MIN_FRACTION = 0.2f
    }
}
