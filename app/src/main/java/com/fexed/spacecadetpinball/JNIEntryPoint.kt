package com.fexed.spacecadetpinball

import android.util.Log
import com.fexed.spacecadetpinball.data.nativebridge.NativeCallbacks


object JNIEntryPoint {
    private const val TAG = "JNIEntryPoint"

    private inline fun <T> guarded(fallback: T, block: () -> T): T = try {
        block()
    } catch (throwable: Throwable) {
        Log.e(TAG, "Native callback failed", throwable)
        fallback
    }

    @JvmStatic
    fun setState(state: Int) {
        guarded(Unit) { NativeCallbacks.handler?.onStateChanged(state) }
    }

    @JvmStatic
    fun setBallInPlunger(isInPlunger: Boolean) {
        guarded(Unit) { NativeCallbacks.handler?.onBallInPlungerChanged(isInPlunger) }
    }

    @JvmStatic
    fun addHighScore(score: Int) {
        guarded(Unit) { NativeCallbacks.handler?.onHighScorePresented(score) }
    }

    @JvmStatic
    fun getHighScore(): Int = guarded(0) { NativeCallbacks.handler?.onHighScoreRequested() ?: 0 }

    @JvmStatic
    fun setRemainingBalls(balls: Int) {
        guarded(Unit) { NativeCallbacks.handler?.onRemainingBalls(balls) }
    }

    @JvmStatic
    fun printString(string: String?, type: Int) {
        guarded(Unit) { NativeCallbacks.handler?.onStringPresented(string.orEmpty(), type) }
    }

    @JvmStatic
    fun clearText(type: Int) {
        guarded(Unit) { NativeCallbacks.handler?.onTextCleared(type) }
    }

    @JvmStatic
    fun postScore(score: Int) {
        guarded(Unit) { NativeCallbacks.handler?.onScorePosted(score) }
    }

    @JvmStatic
    fun postBallCount(count: Int) {
        guarded(Unit) { NativeCallbacks.handler?.onBallCount(count) }
    }

    @JvmStatic
    fun cheatsUsed() {
        guarded(Unit) { NativeCallbacks.handler?.onCheatsUsed() }
    }

    @JvmStatic
    fun gameIsReady() {
        guarded(Unit) { NativeCallbacks.handler?.onGameReady() }
    }
}
