package com.fexed.spacecadetpinball.domain.model

/** Things that happen in the running game, independent of who reacts to them. */
sealed interface GameEvent {
    data class HighScorePresented(val score: Int, val isPersonalBest: Boolean) : GameEvent
    data class ScoreUploaded(val username: String) : GameEvent
    data object LevelStarted : GameEvent
    data object LevelFinished : GameEvent
    data object CheatUsed : GameEvent
}
