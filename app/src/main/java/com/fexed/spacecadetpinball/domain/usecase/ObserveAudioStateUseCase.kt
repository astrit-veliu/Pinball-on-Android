package com.fexed.spacecadetpinball.domain.usecase

import com.fexed.spacecadetpinball.domain.model.AudioState
import com.fexed.spacecadetpinball.domain.repository.SettingsRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged

/** Music plays only while the game is in the foreground and not paused. */
class ObserveAudioStateUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
) {
    operator fun invoke(paused: Flow<Boolean>, foreground: Flow<Boolean>): Flow<AudioState> =
        combine(settingsRepository.settings, paused, foreground) { settings, isPaused, inForeground ->
            AudioState(
                enabled = settings.musicEnabled,
                playing = inForeground && !isPaused,
                volumePercent = settings.volume,
            )
        }.distinctUntilChanged()
}
