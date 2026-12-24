package com.fexed.spacecadetpinball.ui.game.model

sealed interface GameMessage {
    data class NewHighScore(val score: Int) : GameMessage

    data class ScoreUploaded(val username: String) : GameMessage

    data object PlungerHint : GameMessage

    data object RestartPrompt : GameMessage
}
