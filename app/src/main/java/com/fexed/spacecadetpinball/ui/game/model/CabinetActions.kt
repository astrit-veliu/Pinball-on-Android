package com.fexed.spacecadetpinball.ui.game.model

import com.fexed.spacecadetpinball.domain.model.GameKey

interface CabinetActions {
    fun press(key: GameKey)
    fun release(key: GameKey)
    fun togglePause()
    fun onReplayClick()
    fun onReplayLongClick()
}
