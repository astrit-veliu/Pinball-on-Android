package com.fexed.spacecadetpinball.ui.base.composable

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.fexed.spacecadetpinball.ui.theme.Arcade

@Composable
fun ArcadeToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    accent: Color = Arcade.Green,
) {
    val shape = RoundedCornerShape(4.dp)
    Box(
        modifier = modifier
            .size(width = 60.dp, height = 32.dp)
            .clip(shape)
            .background(Arcade.Void)
            .border(width = 2.dp, color = if (checked) accent else Arcade.PanelEdge, shape = shape)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
            .padding(3.dp),
    ) {
        Box(
            modifier = Modifier
                .align(if (checked) Alignment.CenterEnd else Alignment.CenterStart)
                .size(width = 26.dp, height = 22.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(if (checked) accent else Arcade.PanelEdge),
        )
    }
}
