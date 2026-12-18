package com.fexed.spacecadetpinball.domain.usecase

import com.fexed.spacecadetpinball.domain.model.ScoreSubmission
import com.fexed.spacecadetpinball.domain.repository.LeaderboardRepository
import com.fexed.spacecadetpinball.domain.repository.SettingsRepository
import com.fexed.spacecadetpinball.domain.util.DomainConstants.UNREGISTERED_USER_ID
import com.fexed.spacecadetpinball.domain.util.edit
import javax.inject.Inject

class UploadScoreUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val leaderboard: LeaderboardRepository
) {
    suspend operator fun invoke(): Result<ScoreSubmission>? {
        val current = settingsRepository.settings.value
        val username = current.username?.takeIf { it.isNotEmpty() } ?: return null

        return leaderboard
            .submitScore(userId = current.userId, username = username, score = current.highScore)
            .onSuccess { submission ->
                settingsRepository.edit { latest ->
                    if (latest.userId == UNREGISTERED_USER_ID) latest.copy(userId = submission.userId) else latest
                }
            }
    }
}
