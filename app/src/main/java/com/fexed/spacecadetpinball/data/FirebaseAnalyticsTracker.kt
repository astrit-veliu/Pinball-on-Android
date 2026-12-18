package com.fexed.spacecadetpinball.data

import android.content.Context
import android.os.Bundle
import com.fexed.spacecadetpinball.domain.contract.Analytics
import com.fexed.spacecadetpinball.domain.model.AnalyticsEvent
import com.google.firebase.analytics.FirebaseAnalytics
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseAnalyticsTracker @Inject constructor(
    @ApplicationContext context: Context,
) : Analytics {

    private val firebase = FirebaseAnalytics.getInstance(context)

    override fun log(event: AnalyticsEvent) {
        when (event) {
            AnalyticsEvent.AppOpen -> firebase.logEvent(FirebaseAnalytics.Event.APP_OPEN, null)
            AnalyticsEvent.LevelStart -> firebase.logEvent(FirebaseAnalytics.Event.LEVEL_START, null)
            AnalyticsEvent.LevelEnd -> firebase.logEvent(FirebaseAnalytics.Event.LEVEL_END, null)
            AnalyticsEvent.CheatUsed -> firebase.logEvent("cheat_used", null)
            is AnalyticsEvent.PostScore -> firebase.logEvent(
                FirebaseAnalytics.Event.POST_SCORE,
                Bundle().apply { putInt(FirebaseAnalytics.Param.SCORE, event.score) },
            )
            is AnalyticsEvent.GamesPerSession -> firebase.logEvent(
                "games_per_session",
                Bundle().apply { putInt("games_per_session", event.count) },
            )
        }
    }
}
