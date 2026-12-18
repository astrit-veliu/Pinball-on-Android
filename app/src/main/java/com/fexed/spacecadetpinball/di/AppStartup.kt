package com.fexed.spacecadetpinball.di

import com.fexed.spacecadetpinball.data.nativebridge.GameVolumeSync
import com.fexed.spacecadetpinball.data.nativebridge.NativeCallbacks
import com.fexed.spacecadetpinball.data.nativebridge.NativeGameSession
import com.fexed.spacecadetpinball.domain.usecase.LogGameEventUseCase
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/** Composition root work done once per process: connects the native game to the app. */
@Singleton
class AppStartup @Inject constructor(
    private val session: NativeGameSession,
    private val volumeSync: GameVolumeSync,
    private val logGameEvent: LogGameEventUseCase,
    @ApplicationScope private val scope: CoroutineScope,
) {
    fun run() {
        NativeCallbacks.handler = session
        volumeSync.start(scope)
        scope.launch { session.events.collect { event -> logGameEvent(event) } }
    }
}
