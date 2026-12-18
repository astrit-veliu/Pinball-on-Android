package com.fexed.spacecadetpinball.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import com.fexed.spacecadetpinball.R
import com.fexed.spacecadetpinball.ui.theme.Arcade

val BauhausFontFamily = FontFamily(Font(resId = R.font.bauhauscheavy))

private val ArcadeColorScheme = darkColorScheme(
    primary = Arcade.Cyan,
    onPrimary = Arcade.Void,
    secondary = Arcade.Magenta,
    onSecondary = Arcade.Void,
    tertiary = Arcade.Amber,
    background = Arcade.Void,
    onBackground = Arcade.Text,
    surface = Arcade.Panel,
    onSurface = Arcade.Text,
    surfaceVariant = Arcade.Cabinet,
    onSurfaceVariant = Arcade.TextDim,
    outline = Arcade.PanelEdge,
    error = Arcade.Red,
)

@Composable
fun PinballTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = ArcadeColorScheme, content = content)
}
