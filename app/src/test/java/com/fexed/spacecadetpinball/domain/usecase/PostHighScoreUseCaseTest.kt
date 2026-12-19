package com.fexed.spacecadetpinball.domain.usecase

import com.fexed.spacecadetpinball.domain.fake.FakeSettingsRepository
import com.fexed.spacecadetpinball.domain.model.GameSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PostHighScoreUseCaseTest {

    @Test
    fun `higher score becomes personal best and is stored`() {
        val settings = FakeSettingsRepository(GameSettings(highScore = 1))

        assertTrue(PostHighScoreUseCase(settings = settings)(score = 2))
        assertEquals(2, settings.settings.value.highScore)
    }

    @Test
    fun `equal score is not a new personal best`() {
        val settings = FakeSettingsRepository(GameSettings(highScore = 2))

        assertFalse(PostHighScoreUseCase(settings = settings)(score = 2))
        assertEquals(2, settings.settings.value.highScore)
    }

    @Test
    fun `score is ignored once cheats were used`() {
        val settings = FakeSettingsRepository(GameSettings(highScore = 1, cheatsUsed = true))

        assertFalse(PostHighScoreUseCase(settings = settings)(score = 100))
        assertEquals(1, settings.settings.value.highScore)
    }
}
