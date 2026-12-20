package com.fexed.spacecadetpinball.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class GameViewportTest {

    @Test
    fun `board aspect is the table aspect scaled by the board's share`() {
        val viewport = GameViewport(tableAspect = 1.5f, boardFraction = 0.6f)

        assertEquals(0.9f, viewport.boardAspect, 0.0001f)
    }

    @Test
    fun `a full-width board keeps the table aspect`() {
        assertEquals(1.5f, GameViewport(tableAspect = 1.5f, boardFraction = 1f).boardAspect, 0.0001f)
    }
}
