package com.fexed.spacecadetpinball.data.nativebridge

interface NativeCallbackHandler {

    fun onStateChanged(state: Int)

    fun onBallInPlungerChanged(inPlunger: Boolean)

    fun onHighScorePresented(score: Int)

    fun onHighScoreRequested(): Int

    fun onRemainingBalls(balls: Int)

    fun onStringPresented(text: String, slot: Int)

    fun onTextCleared(slot: Int)

    fun onScorePosted(score: Int)

    fun onBallCount(count: Int)

    fun onCheatsUsed()

    fun onGameReady()
}