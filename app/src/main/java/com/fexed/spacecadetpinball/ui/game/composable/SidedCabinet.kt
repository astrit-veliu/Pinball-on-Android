package com.fexed.spacecadetpinball.ui.game.composable

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.fexed.spacecadetpinball.domain.model.GameKey
import com.fexed.spacecadetpinball.ui.game.model.Arrow
import com.fexed.spacecadetpinball.ui.game.model.CabinetLayout
import com.fexed.spacecadetpinball.ui.game.model.CabinetState

@Composable
internal fun SidedCabinet(layout: CabinetLayout.Sided, state: CabinetState) {
    PlateBox(rect = layout.left) {
        val viewMaxWidth = maxWidth
        val dome = minOf(viewMaxWidth.value * 0.62f, maxHeight.value * 0.28f, MAX_DOME_DP).dp
        // alone: this panel also carries the system keys and the third nudge key
        val alone = layout.right == null
        val smallKey = ((viewMaxWidth - 24.dp - 12.dp) / 3f).coerceIn(32.dp, 44.dp)
        val nudge = if (alone) smallKey else (dome * 0.46f).coerceAtLeast(40.dp)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Start + WindowInsetsSides.Vertical))
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // floating mode: score and system keys float over the table instead
                if (state.settings.stickyTopBar) {
                    ScoreDisplay(
                        state = state,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height((viewMaxWidth * 0.62f).coerceIn(84.dp, 150.dp)),
                        showTexts = true,
                    )
                    if (alone) SystemKeysRow(state = state, edge = smallKey)
                }
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (state.settings.tiltButtons) {
                    Row(horizontalArrangement = Arrangement.spacedBy(if (alone) 6.dp else 8.dp)) {
                        NudgeKey(
                            key = GameKey.NudgeLeft,
                            arrow = Arrow.Left,
                            actions = state.actions,
                            edge = nudge
                        )
                        NudgeKey(
                            key = GameKey.NudgeUp,
                            arrow = Arrow.Up,
                            actions = state.actions,
                            edge = nudge
                        )
                        if (alone) {
                            NudgeKey(
                                key = GameKey.NudgeRight,
                                arrow = Arrow.Right,
                                actions = state.actions,
                                edge = nudge
                            )
                        }
                    }
                }
                LeftFlipper(state = state, size = dome)
            }
        }
    }

    layout.right?.let { right ->
        PlateBox(rect = right) {
            val dome = minOf(maxWidth.value * 0.62f, maxHeight.value * 0.28f, MAX_DOME_DP).dp
            val key = ((maxWidth - 36.dp) / 2f).coerceIn(36.dp, 52.dp)
            val nudge = (dome * 0.46f).coerceAtLeast(40.dp)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.End + WindowInsetsSides.Vertical))
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                if (state.settings.stickyTopBar) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            ReplayKey(state = state, edge = key)
                            PauseKey(state = state, edge = key)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            CheatLamp(visible = state.settings.cheatsUsed, edge = key)
                            SettingsKey(state = state, edge = key)
                        }
                    }
                }
                PlungerDome(state = state, size = dome * 0.8f)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (state.settings.tiltButtons) {
                        NudgeKey(
                            key = GameKey.NudgeRight,
                            arrow = Arrow.Right,
                            actions = state.actions,
                            edge = nudge
                        )
                    }
                    RightFlipper(state = state, size = dome)
                }
            }
        }
    }
}

@Composable
private fun SystemKeysRow(state: CabinetState, edge: Dp) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        ReplayKey(state = state, edge = edge)
        PauseKey(state = state, edge = edge)
        SettingsKey(state = state, edge = edge)
    }
}
