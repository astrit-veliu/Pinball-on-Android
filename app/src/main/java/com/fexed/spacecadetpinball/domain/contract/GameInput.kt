package com.fexed.spacecadetpinball.domain.contract

import com.fexed.spacecadetpinball.domain.model.GameKey

interface GameInput {
    fun press(key: GameKey)
    fun release(key: GameKey)

    /** Types [text] as individual key taps (used for the game's cheat codes). */
    fun type(text: String)
}
