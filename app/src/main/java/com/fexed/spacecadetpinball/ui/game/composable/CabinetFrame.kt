package com.fexed.spacecadetpinball.ui.game.composable

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.fexed.spacecadetpinball.ui.game.draw.cabinetBackground
import com.fexed.spacecadetpinball.ui.game.model.CabinetLayout

@Composable
internal fun CabinetFrame(
    layout: CabinetLayout,
    animateLights: Boolean,
    showBorder: Boolean = true,
    modifier: Modifier = Modifier,
) {
    Spacer(modifier = modifier.fillMaxSize().cabinetBackground(layout = layout, showBorder = showBorder))
    if (showBorder && !layout.playfield.isEmpty) LedRing(playfield = layout.playfield, animate = animateLights, modifier = modifier)
}
