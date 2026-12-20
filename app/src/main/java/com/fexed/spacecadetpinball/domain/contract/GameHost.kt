package com.fexed.spacecadetpinball.domain.contract

interface GameHost {

    fun applyVolume(percent: Int)

    fun applyString(id: Int, text: String)

    fun readCheatsUsed(): Boolean

    fun readViewportAspect(): Float
    fun readBoardFraction(): Float

    fun applyPaused(paused: Boolean)
}