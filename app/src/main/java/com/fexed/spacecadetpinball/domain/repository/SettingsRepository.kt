package com.fexed.spacecadetpinball.domain.repository

import com.fexed.spacecadetpinball.domain.model.GameSettings
import kotlinx.coroutines.flow.StateFlow

interface SettingsRepository {
    val settings: StateFlow<GameSettings>

    fun <R> update(transform: (GameSettings) -> Pair<GameSettings, R>): R
}
