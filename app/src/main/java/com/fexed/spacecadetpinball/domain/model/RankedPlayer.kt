package com.fexed.spacecadetpinball.domain.model

data class RankedPlayer(
    val rank: Int,
    val entry: LeaderboardEntry,
    val score: Int,
    val isCurrentUser: Boolean,
)
