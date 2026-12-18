package com.fexed.spacecadetpinball.domain.contract

/** Lets the screen that owns the native game attach itself to, and detach from, the app. */
interface GameHostBinder {
    fun bind(host: GameHost)
    fun unbind(host: GameHost)
}
