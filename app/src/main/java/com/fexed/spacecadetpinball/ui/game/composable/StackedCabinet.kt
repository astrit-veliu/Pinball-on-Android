package com.fexed.spacecadetpinball.ui.game.composable

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.fexed.spacecadetpinball.domain.model.GameKey
import com.fexed.spacecadetpinball.ui.game.model.Arrow
import com.fexed.spacecadetpinball.ui.game.model.CabinetLayout
import com.fexed.spacecadetpinball.ui.game.model.CabinetState

@Composable
internal fun StackedCabinet(layout: CabinetLayout.Stacked, state: CabinetState) {
    layout.header?.let { header ->
        PlateBox(rect = header) {
            val key = (maxHeight * 0.5f).coerceIn(36.dp, 52.dp)
            val viewMaxHeight = maxHeight
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ReplayKey(state = state, edge = key)
                    PauseKey(state = state, edge = key)
                }
                if (state.hasHudText) {
                    ScoreDisplay(
                        state = state,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        showTexts = viewMaxHeight > 88.dp
                    )
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CheatLamp(visible = state.settings.cheatsUsed, edge = key)
                    SettingsKey(state = state, edge = key)
                }
            }
        }
    }
    layout.deck?.let { deck ->
        PlateBox(rect = deck) {
            val dome = minOf(maxHeight.value * 0.5f, maxWidth.value * 0.26f, MAX_DOME_DP).dp
            val plunger = dome * 0.78f
            val nudge = (dome * 0.52f).coerceAtLeast(40.dp)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
                    .padding(14.dp),
            ) {
                LeftFlipper(
                    state = state,
                    size = dome,
                    modifier = Modifier.align(Alignment.BottomStart)
                )
                RightFlipper(state = state, size = dome, modifier = Modifier.align(Alignment.BottomEnd))
                Column(
                    modifier = Modifier.align(Alignment.BottomCenter),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (state.settings.tiltButtons) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                            NudgeKey(
                                key = GameKey.NudgeRight,
                                arrow = Arrow.Right,
                                actions = state.actions,
                                edge = nudge
                            )
                        }
                    }
                    PlungerDome(state = state, size = plunger)
                }
            }
        }
    }
}
