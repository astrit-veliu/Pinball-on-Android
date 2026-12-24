package com.fexed.spacecadetpinball.ui.settings.composable

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.fexed.spacecadetpinball.ui.base.composable.ArcadeRow
import com.fexed.spacecadetpinball.ui.base.composable.ArcadeToggle
import com.fexed.spacecadetpinball.ui.theme.Arcade

@Composable
fun ToggleRow(
    @StringRes label: Int,
    checked: Boolean,
    accent: androidx.compose.ui.graphics.Color = Arcade.Cyan,
    onCheckedChange: (Boolean) -> Unit,
) {
    ArcadeRow(label = stringResource(label)) {
        ArcadeToggle(checked = checked, onCheckedChange = onCheckedChange, accent = accent)
    }
}
