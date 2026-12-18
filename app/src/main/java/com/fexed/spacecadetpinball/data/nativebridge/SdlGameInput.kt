package com.fexed.spacecadetpinball.data.nativebridge

import android.util.Log
import android.view.KeyEvent
import com.fexed.spacecadetpinball.domain.contract.GameInput
import com.fexed.spacecadetpinball.domain.contract.GameSession
import javax.inject.Inject
import javax.inject.Singleton
import org.libsdl.app.SDLActivity

@Singleton
class SdlGameInput @Inject constructor(
    private val session: GameSession,
) : GameInput {

    override fun press(keyCode: Int) = send(keyCode = keyCode, down = true)

    override fun release(keyCode: Int) = send(keyCode = keyCode, down = false)

    override fun type(text: String) {
        text.mapNotNull(::keyCodeFor).forEach { keyCode ->
            press(keyCode)
            release(keyCode)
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
