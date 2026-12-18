package com.fexed.spacecadetpinball.domain.contract

interface GameInput {

    fun press(keyCode: Int)

    fun release(keyCode: Int)

    fun type(text: String)
}