package com.fexed.spacecadetpinball.domain.repository

import com.fexed.spacecadetpinball.domain.model.LeaderboardEntry
import com.fexed.spacecadetpinball.domain.model.ScoreSubmission

interface LeaderboardRepository {

    suspend fun fetchRanking(): Result<List<LeaderboardEntry>>

    suspend fun submitScore(userId: String, username: String, score: Int): Result<ScoreSubmission>
}