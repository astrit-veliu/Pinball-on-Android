package com.fexed.spacecadetpinball.domain

import com.fexed.spacecadetpinball.domain.model.GameSettings
import com.fexed.spacecadetpinball.domain.repository.SettingsRepository
import com.fexed.spacecadetpinball.domain.usecase.PostHighScoreUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PostHighScoreUseCaseTest {

    private class FakeSettings(initial: GameSettings) : SettingsRepository {
        private val state = MutableStateFlow(initial)
        override val settings: StateFlow<GameSettings> = state

        override fun <R> update(transform: (GameSettings) -> Pair<GameSettings, R>): R {
            val (next, result) = transform(state.value)
            state.value = next
            return result
        }
    }

    @Test
    fun `higher score becomes personal best and is stored`() {
        val settings = FakeSettings(GameSettings(highScore = 1))
        val useCase = PostHighScoreUseCase(settings = settings)

        assertTrue(useCase(score = 2))
        assertEquals(2, settings.settings.value.highScore)
    }

    @Test
    fun `equal score is not a new personal best`() {
        val settings = FakeSettings(GameSettings(highScore = 2))

        assertFalse(PostHighScoreUseCase(settings = settings)(score = 2))
        assertEquals(2, settings.settings.value.highScore)
    }

    @Test
    fun `score is ignored once cheats were used`() {
        val settings = FakeSettings(GameSettings(highScore = 1, cheatsUsed = true))

        assertFalse(PostHighScoreUseCase(settings = settings)(score = 100))
        assertEquals(1, settings.settings.value.highScore)
    }
}
