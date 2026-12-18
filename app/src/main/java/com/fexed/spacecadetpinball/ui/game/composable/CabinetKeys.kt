package com.fexed.spacecadetpinball.ui.game.composable

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import com.fexed.spacecadetpinball.R
import com.fexed.spacecadetpinball.domain.model.GameKey
import com.fexed.spacecadetpinball.ui.game.model.CabinetState
import com.fexed.spacecadetpinball.ui.theme.Arcade
import kotlin.time.Duration.Companion.milliseconds

@Composable
internal fun ReplayKey(state: CabinetState, edge: Dp) = SystemKey(
    iconRes = R.drawable.replay,
    contentDescription = stringResource(R.string.reset),
    edge = edge,
    onClick = state.actions::onReplayClick,
    onLongClick = state.actions::onReplayLongClick,
)

@Composable
internal fun PauseKey(state: CabinetState, edge: Dp) = SystemKey(
    iconRes = if (state.paused) R.drawable.play else R.drawable.pause,
    contentDescription = null,
    edge = edge,
    onClick = state.actions::togglePause,
    color = Arcade.Green,
)

@Composable
internal fun SettingsKey(state: CabinetState, edge: Dp) = SystemKey(
    iconRes = R.drawable.settings,
    contentDescription = stringResource(R.string.Settings),
    edge = edge,
    onClick = state.onOpenSettings,
    color = Arcade.Magenta,
)

@Composable
internal fun CheatLamp(visible: Boolean, edge: Dp) {
    Box(modifier = Modifier.size(edge), contentAlignment = Alignment.Center) {
        if (visible) {
            Icon(
                painter = painterResource(R.drawable.warn),
                contentDescription = null,
                tint = Arcade.Amber,
                modifier = Modifier.size(edge * 0.6f),
            )
        }
    }
}

@Composable
internal fun LeftFlipper(state: CabinetState, size: Dp, modifier: Modifier = Modifier) = KeyDome(
    key = GameKey.LeftFlipper,
    actions = state.actions,
    color = Arcade.Cyan,
    size = size,
    modifier = modifier,
    label = stringResource(R.string.left),
    font = state.font,
    heldElsewhere = state.leftHeld,
    onHeldChange = state.onLeftHeld,
)

@Composable
internal fun RightFlipper(state: CabinetState, size: Dp, modifier: Modifier = Modifier) = KeyDome(
    key = GameKey.RightFlipper,
    actions = state.actions,
    color = Arcade.Cyan,
    size = size,
    modifier = modifier,
    label = stringResource(R.string.right),
    font = state.font,
    heldElsewhere = state.rightHeld,
    onHeldChange = state.onRightHeld,
)

@Composable
internal fun PlungerDome(state: CabinetState, size: Dp, modifier: Modifier = Modifier) {
    val waiting = state.hud.value.ballInPlunger
    var pulse by remember { mutableStateOf(false) }
    LaunchedEffect(waiting) {
        pulse = false
        while (waiting) {
            kotlinx.coroutines.delay(BLINK_MS.milliseconds)
            pulse = !pulse
        }
    }
    KeyDome(
        key = GameKey.Plunger,
        actions = state.actions,
        color = Arcade.Red,
        size = size,
        modifier = modifier,
        label = stringResource(R.string.plunger),
        font = state.font,
        glowing = waiting && pulse,
    )
}
