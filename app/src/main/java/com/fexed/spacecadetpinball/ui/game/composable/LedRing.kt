package com.fexed.spacecadetpinball.ui.game.composable

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.fexed.spacecadetpinball.ui.game.CabinetMetrics
import com.fexed.spacecadetpinball.ui.game.draw.ChasePattern
import com.fexed.spacecadetpinball.ui.game.draw.LED_CHASE_LENGTH
import com.fexed.spacecadetpinball.ui.game.draw.LED_CHASE_PERIOD
import com.fexed.spacecadetpinball.ui.game.draw.LED_STEP_MS
import com.fexed.spacecadetpinball.ui.game.draw.LedOff
import com.fexed.spacecadetpinball.ui.game.draw.LedRadius
import com.fexed.spacecadetpinball.ui.game.draw.LedSpacing
import com.fexed.spacecadetpinball.ui.game.draw.forEachPointOnRing
import kotlinx.coroutines.delay

@Composable
fun LedRing(playfield: Rect, animate: Boolean, modifier: Modifier) {
    var step by remember { mutableIntStateOf(0) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle

    LaunchedEffect(animate, lifecycle) {
        if (!animate) return@LaunchedEffect
        // Stops by itself while the screen is not resumed (no background work).
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) {
                delay(LED_STEP_MS)
                step = (step + 1) % LED_CHASE_PERIOD
            }
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val bounds = Rect(Offset.Zero, size)
        val ring = playfield.inflate(CabinetMetrics.Bezel.toPx() / 2f)
        val radius = LedRadius.toPx()
        var index = 0

        forEachPointOnRing(ring = ring, spacing = LedSpacing.toPx()) { point ->
            if (bounds.contains(point)) {
                val phase = (index - step).mod(LED_CHASE_PERIOD)
                if (phase < LED_CHASE_LENGTH) {
                    val color = ChasePattern[(index / LED_CHASE_PERIOD) % ChasePattern.size]
                    drawCircle(
                        color = color.copy(alpha = 0.25f),
                        radius = radius * 2.4f,
                        center = point
                    )
                    drawCircle(color = color, radius = radius, center = point)
                } else {
                    drawCircle(color = LedOff, radius = radius, center = point)
                }
            }
            index++
        }
    }
}