package com.fexed.spacecadetpinball.domain.model

data class LeaderboardEntry(

    val username: String,

    val uid: String,

    val lastUploadedMillis: Long,

    val normalScore: Int,

    val cheatScore: Int
)
