package com.fexed.spacecadetpinball.ui.game.composable

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.dp
import com.fexed.spacecadetpinball.ui.game.model.CabinetState


@Composable
internal fun FloatingHud(playfield: Rect, state: CabinetState) {
    PlateBox(rect = playfield) {
        Box(modifier = Modifier.fillMaxSize().padding(8.dp)) {
            Row(
                modifier = Modifier.align(Alignment.TopStart).alpha(FLOATING_ALPHA),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                ReplayKey(state = state, edge = FLOATING_KEY)
                PauseKey(state = state, edge = FLOATING_KEY)
            }
            Row(
                modifier = Modifier.align(Alignment.TopEnd).alpha(FLOATING_ALPHA),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                CheatLamp(visible = state.settings.cheatsUsed, edge = FLOATING_KEY)
                SettingsKey(state = state, edge = FLOATING_KEY)
            }
            if (state.hasHudText) {
                ScoreDisplay(
                    state = state,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(horizontal = FLOATING_KEY * 2 + 14.dp)
                        .fillMaxWidth()
                        .height(FLOATING_KEY)
                        .alpha(FLOATING_ALPHA),
                    showTexts = false,
                )
            }
        }
    }
}

private val FLOATING_KEY = 40.dp
private const val FLOATING_ALPHA = 0.88f
