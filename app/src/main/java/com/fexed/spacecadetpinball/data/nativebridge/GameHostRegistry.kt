package com.fexed.spacecadetpinball.data.nativebridge

import com.fexed.spacecadetpinball.domain.contract.GameHost
import com.fexed.spacecadetpinball.domain.contract.GameHostBinder
import java.util.concurrent.CopyOnWriteArrayList
import javax.inject.Inject
import javax.inject.Singleton

/** Holds the screen currently hosting the native game, for the data-layer collaborators. */
@Singleton
class GameHostRegistry @Inject constructor() : GameHostBinder {

    @Volatile
    var host: GameHost? = null
        private set

    private val onBindListeners = CopyOnWriteArrayList<() -> Unit>()

    fun doOnBind(action: () -> Unit) {
        onBindListeners += action
    }

    override fun bind(host: GameHost) {
        this.host = host
        onBindListeners.forEach { it() }
    }

    override fun unbind(host: GameHost) {
        if (this.host === host) this.host = null
    }
}
