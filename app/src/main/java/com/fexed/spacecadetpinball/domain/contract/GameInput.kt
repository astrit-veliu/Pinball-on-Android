package com.fexed.spacecadetpinball.domain.contract

import com.fexed.spacecadetpinball.domain.model.GameKey

interface GameInput {
    fun press(key: GameKey)
    fun release(key: GameKey)

    fun type(text: String)
}
