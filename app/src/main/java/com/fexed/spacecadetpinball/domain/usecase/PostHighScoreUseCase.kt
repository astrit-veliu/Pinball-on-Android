package com.fexed.spacecadetpinball.domain.usecase

import com.fexed.spacecadetpinball.domain.repository.SettingsRepository
import javax.inject.Inject

class PostHighScoreUseCase @Inject constructor(
    private val settings: SettingsRepository,
) {
    operator fun invoke(score: Int): Boolean = settings.update { current ->
        if (!current.cheatsUsed && score > current.highScore) {
            current.copy(highScore = score) to true
        } else {
            current to false
        }
    }
}
