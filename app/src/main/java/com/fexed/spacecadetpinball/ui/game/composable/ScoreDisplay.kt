package com.fexed.spacecadetpinball.ui.game.composable

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fexed.spacecadetpinball.R
import com.fexed.spacecadetpinball.ui.base.composable.ArcadeText
import com.fexed.spacecadetpinball.ui.game.model.CabinetState
import com.fexed.spacecadetpinball.ui.theme.Arcade
import com.fexed.spacecadetpinball.ui.theme.ArcadeMono

@Composable
internal fun ScoreDisplay(state: CabinetState, modifier: Modifier = Modifier, showTexts: Boolean) {
    if (!state.hasHudText) return
    val hud = state.hud.value
    val settings = state.settings
    val shape = RoundedCornerShape(8.dp)
    BoxWithConstraints(
        modifier = modifier
            .clip(shape)
            .background(Brush.verticalGradient(listOf(Color(0xFF020208), Color(0xFF0B0A22))))
            .border(width = 2.dp, color = Arcade.PanelEdge, shape = shape),
    ) {
        val textRows = showTexts && settings.showMission && maxHeight > 84.dp
        val scoreSize = minOf(
            (maxWidth.value - 16f) / (SCORE_DIGITS * MONO_CHAR_WIDTH),
            maxHeight.value * if (textRows) 0.30f else 0.52f,
        ).coerceAtLeast(10f)

        val digits = hud.score.coerceAtLeast(0).toString()
        val padded = digits.padStart(SCORE_DIGITS, '0')
        val score = buildAnnotatedString {
            withStyle(SpanStyle(color = Arcade.Cyan.copy(alpha = 0.16f))) {
                append(
                    padded.dropLast(
                        digits.length
                    )
                )
            }
            withStyle(SpanStyle(color = Arcade.Cyan)) { append(padded.takeLast(digits.length)) }
        }
        val balls = if (state.settings.remainingBallsIndicator) {
            stringResource(R.string.remainingballs, hud.remainingBalls)
        } else {
            stringResource(R.string.balls, hud.ballCount)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            if (settings.showScore) androidx.compose.material3.Text(
                text = score,
                maxLines = 1,
                softWrap = false,
                fontFamily = ArcadeMono,
                fontWeight = FontWeight.Bold,
                fontSize = scoreSize.sp,
                style = TextStyle(
                    shadow = Shadow(
                        color = Arcade.Cyan.copy(alpha = 0.6f),
                        blurRadius = 12f
                    )
                ),
            )
            if (settings.showBalls) ArcadeText(
                text = balls,
                color = Arcade.Amber,
                size = 12.sp,
                fontFamily = state.font,
                maxLines = 1,
                glow = true
            )
            if (textRows) {
                ArcadeText(
                    text = hud.info,
                    color = Arcade.Magenta,
                    size = 12.sp,
                    fontFamily = state.font,
                    maxLines = 2
                )
                ArcadeText(
                    text = hud.mission,
                    color = Arcade.Green,
                    size = 12.sp,
                    fontFamily = state.font,
                    maxLines = 2
                )
            }
        }
    }
}

private const val SCORE_DIGITS = 9
private const val MONO_CHAR_WIDTH = 0.62f

/** True when at least one of score, balls or mission is enabled in settings. */
internal val CabinetState.hasHudText: Boolean
    get() = settings.showScore || settings.showBalls || settings.showMission
