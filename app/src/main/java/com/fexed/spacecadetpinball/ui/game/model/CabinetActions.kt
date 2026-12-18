package com.fexed.spacecadetpinball.ui.game.model

import com.fexed.spacecadetpinball.domain.model.GameKey

/** What the cabinet's controls can ask for. Composables depend on this, not on a ViewModel. */
interface CabinetActions {
    fun press(key: GameKey)
    fun release(key: GameKey)
    fun togglePause()
    fun onReplayClick()
    fun onReplayLongClick()
}
