package com.fexed.spacecadetpinball.domain.fake

import com.fexed.spacecadetpinball.domain.model.GameSettings
import com.fexed.spacecadetpinball.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class FakeSettingsRepository(initial: GameSettings = GameSettings()) : SettingsRepository {
    private val state = MutableStateFlow(initial)
    override val settings: StateFlow<GameSettings> = state

    override fun <R> update(transform: (GameSettings) -> Pair<GameSettings, R>): R {
        val (next, result) = transform(state.value)
        state.value = next
        return result
    }
}
