package com.fexed.spacecadetpinball.domain.usecase

import com.fexed.spacecadetpinball.domain.model.GameEvent
import com.fexed.spacecadetpinball.domain.repository.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class PresentHighScoreUseCase(
    private val postHighScore: PostHighScoreUseCase,
    private val uploadScore: UploadScoreUseCase,
    private val settings: SettingsRepository,
    private val scope: CoroutineScope,
) {
    operator fun invoke(score: Int, publish: (GameEvent) -> Unit) {
        // stored right away, the native side reads the high score back immediately
        val personalBest = postHighScore(score)
        publish(GameEvent.HighScorePresented(score = score, isPersonalBest = personalBest))

        if (settings.settings.value.highScore > 0) {
            scope.launch {
                uploadScore()?.onSuccess { publish(GameEvent.ScoreUploaded(it.username)) }
            }
        }
    }
}
