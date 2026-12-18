package com.fexed.spacecadetpinball.ui.game.model

import androidx.compose.runtime.State
import androidx.compose.ui.text.font.FontFamily
import com.fexed.spacecadetpinball.domain.model.GameHud
import com.fexed.spacecadetpinball.domain.model.GameSettings
import com.fexed.spacecadetpinball.ui.game.GameViewModel

class CabinetState(
    val viewModel: GameViewModel,
    val hud: State<GameHud>,
    val settings: GameSettings,
    val paused: Boolean,
    val font: FontFamily,
    val leftHeld: Boolean,
    val rightHeld: Boolean,
    val onLeftHeld: (Boolean) -> Unit,
    val onRightHeld: (Boolean) -> Unit,
    val onOpenSettings: () -> Unit,
)