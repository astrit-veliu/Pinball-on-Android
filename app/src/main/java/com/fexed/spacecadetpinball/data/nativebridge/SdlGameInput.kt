package com.fexed.spacecadetpinball.data.nativebridge

import android.util.Log
import android.view.KeyEvent
import com.fexed.spacecadetpinball.domain.contract.GameInput
import com.fexed.spacecadetpinball.domain.contract.GameSession
import com.fexed.spacecadetpinball.domain.model.GameKey
import javax.inject.Inject
import javax.inject.Singleton
import org.libsdl.app.SDLActivity

/** Feeds key events to the game through SDL. Input is dropped until the game is ready. */
@Singleton
class SdlGameInput @Inject constructor(
    private val session: GameSession,
) : GameInput {

    override fun press(key: GameKey) = send(keyCode = key.toKeyCode(), down = true)

    override fun release(key: GameKey) = send(keyCode = key.toKeyCode(), down = false)

    override fun type(text: String) {
        text.mapNotNull(::keyCodeFor).forEach { keyCode ->
            send(keyCode = keyCode, down = true)
            send(keyCode = keyCode, down = false)
        }
    }

    private fun send(keyCode: Int, down: Boolean) {
        if (!session.ready.value) return
        try {
            if (down) SDLActivity.onNativeKeyDown(keyCode) else SDLActivity.onNativeKeyUp(keyCode)
        } catch (error: UnsatisfiedLinkError) {
            Log.e(TAG, "Native input unavailable", error)
        }
    }

    private fun GameKey.toKeyCode(): Int = when (this) {
        GameKey.LeftFlipper -> KeyEvent.KEYCODE_Z
        GameKey.RightFlipper -> KeyEvent.KEYCODE_SLASH
        GameKey.Plunger -> KeyEvent.KEYCODE_SPACE
        GameKey.NudgeLeft -> KeyEvent.KEYCODE_X
        GameKey.NudgeRight -> KeyEvent.KEYCODE_PERIOD
        GameKey.NudgeUp -> KeyEvent.KEYCODE_DPAD_UP
        GameKey.NewGame -> KeyEvent.KEYCODE_F2
    }

    private fun keyCodeFor(char: Char): Int? = when (char) {
        in 'a'..'z' -> KeyEvent.KEYCODE_A + (char - 'a')
        in 'A'..'Z' -> KeyEvent.KEYCODE_A + (char - 'A')
        in '0'..'9' -> KeyEvent.KEYCODE_0 + (char - '0')
        ' ' -> KeyEvent.KEYCODE_SPACE
        else -> null
    }

    private companion object {
        const val TAG = "SdlGameInput"
    }
}
