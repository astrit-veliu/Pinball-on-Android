package com.fexed.spacecadetpinball.domain.contract

interface GameHostBinder {
    fun bind(host: GameHost)
    fun unbind(host: GameHost)
}
