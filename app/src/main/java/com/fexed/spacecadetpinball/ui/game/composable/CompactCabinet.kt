package com.fexed.spacecadetpinball.ui.game.composable

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.fexed.spacecadetpinball.ui.game.model.CabinetState

@Composable
internal fun CompactCabinet(state: CabinetState) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(10.dp),
    ) {
        Row(
            modifier = Modifier.align(Alignment.TopStart),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ReplayKey(state = state, edge = 40.dp)
            PauseKey(state = state, edge = 40.dp)
        }
        Row(
            modifier = Modifier.align(Alignment.TopEnd),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CheatLamp(visible = state.settings.cheatsUsed, edge = 40.dp)
            SettingsKey(state = state, edge = 40.dp)
        }
        LeftFlipper(state = state, size = 64.dp, modifier = Modifier.align(Alignment.BottomStart))
        RightFlipper(state = state, size = 64.dp, modifier = Modifier.align(Alignment.BottomEnd))
        PlungerDome(state = state, size = 52.dp, modifier = Modifier.align(Alignment.BottomCenter))
    }
}
