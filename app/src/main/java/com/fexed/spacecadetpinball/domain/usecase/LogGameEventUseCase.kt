package com.fexed.spacecadetpinball.domain.usecase

import com.fexed.spacecadetpinball.domain.contract.Analytics
import com.fexed.spacecadetpinball.domain.model.AnalyticsEvent
import com.fexed.spacecadetpinball.domain.model.GameEvent
import javax.inject.Inject

/** Translates game events into analytics events, so game code never talks to analytics. */
class LogGameEventUseCase @Inject constructor(
    private val analytics: Analytics,
) {
    operator fun invoke(event: GameEvent) {
        when (event) {
            is GameEvent.HighScorePresented ->
                if (event.isPersonalBest) analytics.log(AnalyticsEvent.PostScore(event.score))
            GameEvent.LevelStarted -> analytics.log(AnalyticsEvent.LevelStart)
            GameEvent.LevelFinished -> analytics.log(AnalyticsEvent.LevelEnd)
            GameEvent.CheatUsed -> analytics.log(AnalyticsEvent.CheatUsed)
            is GameEvent.ScoreUploaded -> Unit
        }
    }
}
