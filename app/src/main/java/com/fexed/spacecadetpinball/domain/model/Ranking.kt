package com.fexed.spacecadetpinball.domain.model

data class Ranking(
    val players: List<RankedPlayer>,
    val totalPlayers: Int,
    val currentUserRank: Int?,
    val currentUserIndex: Int?,
)
