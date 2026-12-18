package com.fexed.spacecadetpinball.ui.leaderboard.model

import com.fexed.spacecadetpinball.domain.model.LeaderboardEntry

data class RankedPlayer(
    val rank: Int,
    val entry: LeaderboardEntry,
    val score: Int,
    val isCurrentUser: Boolean,
)