package com.fexed.spacecadetpinball.domain.model


sealed interface GameEvent {

    data class HighScorePresented(val score: Int, val isPersonalBest: Boolean) : GameEvent

    data class ScoreUploaded(val username: String) : GameEvent
}