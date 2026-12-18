package com.fexed.spacecadetpinball.ui.game

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.Density
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ViewportTest {

    private val gameAspect = 600f / 416f
    private val density = Density(density = 1f)

    private fun plan(width: Float, height: Float, aspect: Float? = gameAspect) =
        planCabinet(container = Size(width, height), aspect = aspect, density = density)

    private fun assertInside(container: Size, rect: Rect) {
        assertTrue(rect.left >= 0f && rect.top >= 0f)
        assertTrue(rect.right <= container.width + 0.5f && rect.bottom <= container.height + 0.5f)
    }

    @Test
    fun `unknown aspect covers everything`() {
        assertTrue(plan(width = 400f, height = 800f, aspect = null) is CabinetLayout.Booting)
    }

    @Test
    fun `tall phone stacks header, playfield and deck`() {
        val layout = plan(width = 400f, height = 880f)

        assertTrue(layout is CabinetLayout.Stacked)
        assertInside(Size(400f, 880f), layout.playfield)
    }

    @Test
    fun `wide phone puts controls at the sides`() {
        val layout = plan(width = 915f, height = 412f)

        assertTrue(layout is CabinetLayout.Sided)
        assertInside(Size(915f, 412f), layout.playfield)
    }

    @Test
    fun `ultra wide screen keeps the game full height with side panels`() {
        val layout = plan(width = 1000f, height = 430f) // ~21:9

        assertTrue(layout is CabinetLayout.Sided)
        assertTrue(layout.playfield.height > 430f * 0.85f)
    }

    @Test
    fun `square screen picks a layout that fits`() {
        val layout = plan(width = 800f, height = 800f)

        assertTrue(layout is CabinetLayout.Stacked)
        assertInside(Size(800f, 800f), layout.playfield)
    }

    @Test
    fun `tablet in 4 to 3 keeps a sensible playfield`() {
        val layout = plan(width = 1280f, height = 960f)

        assertInside(Size(1280f, 960f), layout.playfield)
        assertTrue(layout.playfield.width > 600f)
    }

    @Test
    fun `playfield keeps the requested aspect ratio at every screen shape`() {
        val shapes = listOf(360f to 800f, 800f to 800f, 1280f to 960f, 915f to 412f, 1000f to 430f, 1200f to 400f)
        for ((width, height) in shapes) {
            val playfield = plan(width, height).playfield
            assertEquals("$width x $height", gameAspect, playfield.width / playfield.height, 0.01f)
        }
    }

    @Test
    fun `playfield is never overlapped by a plate`() {
        for ((width, height) in listOf(360f to 800f, 915f to 412f, 800f to 800f)) {
            val layout = plan(width, height)
            layout.plates.forEach { plate ->
                assertTrue(
                    "plate overlaps playfield at $width x $height",
                    plate.right <= layout.playfield.left + 0.5f ||
                        plate.left >= layout.playfield.right - 0.5f ||
                        plate.bottom <= layout.playfield.top + 0.5f ||
                        plate.top >= layout.playfield.bottom - 0.5f,
                )
            }
        }
    }
}
