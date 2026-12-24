package com.fexed.spacecadetpinball.domain.model

data class GameHud(
    val score: Int = 0,
    val ballCount: Int = 0,
    val remainingBalls: Int = 0,
    val info: String = "",
    val mission: String = "",
    val ballInPlunger: Boolean = false
)
