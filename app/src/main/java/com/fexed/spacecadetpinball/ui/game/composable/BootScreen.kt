package com.fexed.spacecadetpinball.ui.game.composable

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp
import com.fexed.spacecadetpinball.R
import com.fexed.spacecadetpinball.ui.base.composable.ArcadeText
import com.fexed.spacecadetpinball.ui.theme.Arcade
import kotlin.time.Duration.Companion.milliseconds

@Composable
internal fun BootScreen(font: FontFamily) {
    var on by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(BLINK_MS.milliseconds)
            on = !on
        }
    }
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        ArcadeText(
            text = stringResource(R.string.loading).uppercase(),
            color = Arcade.Cyan.copy(alpha = if (on) 1f else 0.25f),
            size = 22.sp,
            fontFamily = font,
            glow = true,
            bold = true,
        )
    }
}
