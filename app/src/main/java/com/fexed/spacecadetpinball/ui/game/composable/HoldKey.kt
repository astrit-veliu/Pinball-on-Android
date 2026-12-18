package com.fexed.spacecadetpinball.ui.game.composable

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import com.fexed.spacecadetpinball.domain.model.GameKey
import com.fexed.spacecadetpinball.ui.game.model.CabinetActions

/**
 * Holds [key] down for as long as a finger stays on the element. The release is in a `finally`
 * block, so cancelled gestures and removal from composition can never leave a key stuck.
 */
@Composable
internal fun Modifier.holdKey(
    key: GameKey,
    actions: CabinetActions,
    onHeldChange: (Boolean) -> Unit = {},
): Modifier {
    val currentOnHeldChange by rememberUpdatedState(onHeldChange)
    return pointerInput(key, actions) {
        awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false)
            actions.press(key)
            currentOnHeldChange(true)
            try {
                waitForUpOrCancellation()
            } finally {
                actions.release(key)
                currentOnHeldChange(false)
            }
        }
    }
}
