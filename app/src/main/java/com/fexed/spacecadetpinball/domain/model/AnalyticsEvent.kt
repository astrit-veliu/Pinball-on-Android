package com.fexed.spacecadetpinball.domain.model

sealed interface AnalyticsEvent {
    data object AppOpen : AnalyticsEvent

    data object LevelStart : AnalyticsEvent

    data object LevelEnd : AnalyticsEvent

    data object CheatUsed : AnalyticsEvent

    data class PostScore(val score: Int) : AnalyticsEvent

    data class GamesPerSession(val count: Int) : AnalyticsEvent
}
