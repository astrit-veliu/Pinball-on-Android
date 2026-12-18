package com.fexed.spacecadetpinball.data.nativebridge

import com.fexed.spacecadetpinball.domain.contract.GameSession
import com.fexed.spacecadetpinball.domain.repository.SettingsRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/** Keeps the native game's volume equal to the volume setting once the game is running. */
@Singleton
class GameVolumeSync @Inject constructor(
    private val registry: GameHostRegistry,
    private val settingsRepository: SettingsRepository,
    private val session: GameSession,
) {
    fun start(scope: CoroutineScope) {
        scope.launch(Dispatchers.Main.immediate) {
            combine(
                settingsRepository.settings.map { it.volume }.distinctUntilChanged(),
                session.ready,
            ) { volume, isReady -> volume.takeIf { isReady } }
                .filterNotNull()
                .collect { volume -> runCatching { registry.host?.applyVolume(volume) } }
        }
    }
}
