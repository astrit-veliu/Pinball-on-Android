package com.fexed.spacecadetpinball.ui.game

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.BoxWithConstraintsScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fexed.spacecadetpinball.R
import com.fexed.spacecadetpinball.domain.GameKey
import com.fexed.spacecadetpinball.ui.game.model.Arrow
import com.fexed.spacecadetpinball.ui.game.model.CabinetState
import com.fexed.spacecadetpinball.ui.base.Arcade
import com.fexed.spacecadetpinball.ui.base.ArcadeMono
import com.fexed.spacecadetpinball.ui.base.composable.ArcadeText
import com.fexed.spacecadetpinball.ui.game.composable.CabinetFrame
import com.fexed.spacecadetpinball.ui.game.model.CabinetLayout
import com.fexed.spacecadetpinball.ui.game.model.GameMessage
import com.fexed.spacecadetpinball.ui.theme.BauhausFontFamily
import com.fexed.spacecadetpinball.ui.util.holdKey
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.Flow
import kotlin.time.Duration.Companion.milliseconds

private const val SCORE_DIGITS = 9
private const val MONO_CHAR_WIDTH = 0.62f


@Composable
fun GameOverlay(
    viewModel: GameViewModel,
    onOpenSettings: () -> Unit,
    onPlayfieldChanged: (Rect) -> Unit,
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val aspect by viewModel.viewportAspect.collectAsStateWithLifecycle()
    val ready by viewModel.ready.collectAsStateWithLifecycle()
    val paused by viewModel.paused.collectAsStateWithLifecycle()
    val plungerOverlayVisible by viewModel.plungerOverlayVisible.collectAsStateWithLifecycle()
    val hud = viewModel.hud.collectAsStateWithLifecycle()
    val currentOnPlayfieldChanged by rememberUpdatedState(onPlayfieldChanged)

    GameMessages(viewModel.messages)

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val density = LocalDensity.current
        val container =
            Size(width = constraints.maxWidth.toFloat(), height = constraints.maxHeight.toFloat())

        val effectiveAspect = aspect
            ?: if (ready && container.height > 0f) container.width / container.height else null
        val layout = remember(container, effectiveAspect, density) {
            planCabinet(container = container, aspect = effectiveAspect, density = density)
        }
        LaunchedEffect(layout.playfield) { currentOnPlayfieldChanged(layout.playfield) }

        var leftHeld by remember { mutableStateOf(false) }
        var rightHeld by remember { mutableStateOf(false) }
        val state = CabinetState(
            viewModel = viewModel,
            hud = hud,
            settings = settings,
            paused = paused,
            font = if (settings.customFonts) BauhausFontFamily else ArcadeMono,
            leftHeld = leftHeld,
            rightHeld = rightHeld,
            onLeftHeld = { leftHeld = it },
            onRightHeld = { rightHeld = it },
            onOpenSettings = onOpenSettings,
        )

        Row(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .holdKey(key = GameKey.LeftFlipper, viewModel = viewModel) { leftHeld = it },
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .holdKey(key = GameKey.RightFlipper, viewModel = viewModel) { rightHeld = it },
            )
        }

        if (plungerOverlayVisible) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .holdKey(key = GameKey.Plunger, viewModel = viewModel)
            )
        }

        CabinetFrame(layout = layout, animateLights = !paused)

        when (layout) {
            CabinetLayout.Booting -> BootScreen(font = state.font)
            is CabinetLayout.Stacked -> StackedCabinet(layout = layout, state = state)
            is CabinetLayout.Sided -> SidedCabinet(layout = layout, state = state)
            is CabinetLayout.Compact -> CompactCabinet(state = state)
        }
    }
}

@Composable
private fun PlateBox(rect: Rect, content: @Composable BoxWithConstraintsScope.() -> Unit) {
    val density = LocalDensity.current
    BoxWithConstraints(
        modifier = Modifier
            .offset { IntOffset(rect.left.roundToInt(), rect.top.roundToInt()) }
            .size(
                width = with(density) { rect.width.toDp() },
                height = with(density) { rect.height.toDp() },
            ),
        content = content,
    )
}

@Composable
private fun BootScreen(font: FontFamily) {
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

@Composable
private fun StackedCabinet(layout: CabinetLayout.Stacked, state: CabinetState) {
    PlateBox(rect = layout.header) {
        val key = (maxHeight * 0.5f).coerceIn(36.dp, 52.dp)
        val viewMaxHeight = maxHeight
        Row(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ReplayKey(state = state, edge = key)
                PauseKey(state = state, edge = key)
            }
            ScoreDisplay(
                state = state,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                showTexts = viewMaxHeight > 88.dp
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                CheatLamp(visible = state.settings.cheatsUsed, edge = key)
                SettingsKey(state = state, edge = key)
            }
        }
    }

    PlateBox(rect = layout.deck) {
        val dome = minOf(maxHeight.value * 0.5f, maxWidth.value * 0.26f, MAX_DOME_DP).dp
        val plunger = dome * 0.78f
        val nudge = (dome * 0.52f).coerceAtLeast(40.dp)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
                .padding(14.dp),
        ) {
            LeftFlipper(
                state = state,
                size = dome,
                modifier = Modifier.align(Alignment.BottomStart)
            )
            RightFlipper(state = state, size = dome, modifier = Modifier.align(Alignment.BottomEnd))
            Column(
                modifier = Modifier.align(Alignment.BottomCenter),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (state.settings.tiltButtons) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NudgeKey(
                            key = GameKey.NudgeLeft,
                            arrow = Arrow.Left,
                            viewModel = state.viewModel,
                            edge = nudge
                        )
                        NudgeKey(
                            key = GameKey.NudgeUp,
                            arrow = Arrow.Up,
                            viewModel = state.viewModel,
                            edge = nudge
                        )
                        NudgeKey(
                            key = GameKey.NudgeRight,
                            arrow = Arrow.Right,
                            viewModel = state.viewModel,
                            edge = nudge
                        )
                    }
                }
                PlungerDome(state = state, size = plunger)
            }
        }
    }
}

@Composable
private fun SidedCabinet(layout: CabinetLayout.Sided, state: CabinetState) {
    PlateBox(rect = layout.left) {
        val viewMaxWidth = maxWidth
        val dome = minOf(viewMaxWidth.value * 0.62f, maxHeight.value * 0.28f, MAX_DOME_DP).dp
        val nudge = (dome * 0.46f).coerceAtLeast(40.dp)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Start + WindowInsetsSides.Vertical))
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            ScoreDisplay(
                state = state,
                modifier = Modifier
                    .fillMaxWidth()
                    .height((viewMaxWidth * 0.62f).coerceIn(84.dp, 150.dp)),
                showTexts = true,
            )
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (state.settings.tiltButtons) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NudgeKey(
                            key = GameKey.NudgeLeft,
                            arrow = Arrow.Left,
                            viewModel = state.viewModel,
                            edge = nudge
                        )
                        NudgeKey(
                            key = GameKey.NudgeUp,
                            arrow = Arrow.Up,
                            viewModel = state.viewModel,
                            edge = nudge
                        )
                    }
                }
                LeftFlipper(state = state, size = dome)
            }
        }
    }

    PlateBox(rect = layout.right) {
        val dome = minOf(maxWidth.value * 0.62f, maxHeight.value * 0.28f, MAX_DOME_DP).dp
        val key = ((maxWidth - 36.dp) / 2f).coerceIn(36.dp, 52.dp)
        val nudge = (dome * 0.46f).coerceAtLeast(40.dp)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.End + WindowInsetsSides.Vertical))
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ReplayKey(state = state, edge = key)
                    PauseKey(state = state, edge = key)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CheatLamp(visible = state.settings.cheatsUsed, edge = key)
                    SettingsKey(state = state, edge = key)
                }
            }
            PlungerDome(state = state, size = dome * 0.8f)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (state.settings.tiltButtons) {
                    NudgeKey(
                        key = GameKey.NudgeRight,
                        arrow = Arrow.Right,
                        viewModel = state.viewModel,
                        edge = nudge
                    )
                }
                RightFlipper(state = state, size = dome)
            }
        }
    }
}

@Composable
private fun CompactCabinet(state: CabinetState) {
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

@Composable
private fun ScoreDisplay(state: CabinetState, modifier: Modifier = Modifier, showTexts: Boolean) {
    val hud = state.hud.value
    val shape = RoundedCornerShape(8.dp)
    BoxWithConstraints(
        modifier = modifier
            .clip(shape)
            .background(Brush.verticalGradient(listOf(Color(0xFF020208), Color(0xFF0B0A22))))
            .border(width = 2.dp, color = Arcade.PanelEdge, shape = shape),
    ) {
        val textRows = showTexts && maxHeight > 84.dp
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
            androidx.compose.material3.Text(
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
            ArcadeText(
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

@Composable
private fun ReplayKey(state: CabinetState, edge: Dp) = SystemKey(
    iconRes = R.drawable.replay,
    contentDescription = stringResource(R.string.reset),
    edge = edge,
    onClick = state.viewModel::onReplayClick,
    onLongClick = state.viewModel::onReplayLongClick,
)

@Composable
private fun PauseKey(state: CabinetState, edge: Dp) = SystemKey(
    iconRes = if (state.paused) R.drawable.play else R.drawable.pause,
    contentDescription = null,
    edge = edge,
    onClick = state.viewModel::togglePause,
    color = Arcade.Green,
)

@Composable
private fun SettingsKey(state: CabinetState, edge: Dp) = SystemKey(
    iconRes = R.drawable.settings,
    contentDescription = stringResource(R.string.Settings),
    edge = edge,
    onClick = state.onOpenSettings,
    color = Arcade.Magenta,
)

@Composable
private fun CheatLamp(visible: Boolean, edge: Dp) {
    Box(modifier = Modifier.size(edge), contentAlignment = Alignment.Center) {
        if (visible) {
            Icon(
                painter = painterResource(R.drawable.warn),
                contentDescription = null,
                tint = Arcade.Amber,
                modifier = Modifier.size(edge * 0.6f),
            )
        }
    }
}

@Composable
private fun LeftFlipper(state: CabinetState, size: Dp, modifier: Modifier = Modifier) = KeyDome(
    key = GameKey.LeftFlipper,
    viewModel = state.viewModel,
    color = Arcade.Cyan,
    size = size,
    modifier = modifier,
    label = stringResource(R.string.left),
    font = state.font,
    heldElsewhere = state.leftHeld,
    onHeldChange = state.onLeftHeld,
)

@Composable
private fun RightFlipper(state: CabinetState, size: Dp, modifier: Modifier = Modifier) = KeyDome(
    key = GameKey.RightFlipper,
    viewModel = state.viewModel,
    color = Arcade.Cyan,
    size = size,
    modifier = modifier,
    label = stringResource(R.string.right),
    font = state.font,
    heldElsewhere = state.rightHeld,
    onHeldChange = state.onRightHeld,
)

@Composable
private fun PlungerDome(state: CabinetState, size: Dp, modifier: Modifier = Modifier) {
    val waiting = state.hud.value.ballInPlunger
    var pulse by remember { mutableStateOf(false) }
    LaunchedEffect(waiting) {
        pulse = false
        while (waiting) {
            kotlinx.coroutines.delay(BLINK_MS.milliseconds)
            pulse = !pulse
        }
    }
    KeyDome(
        key = GameKey.Plunger,
        viewModel = state.viewModel,
        color = Arcade.Red,
        size = size,
        modifier = modifier,
        label = stringResource(R.string.plunger),
        font = state.font,
        glowing = waiting && pulse,
    )
}

@Composable
private fun GameMessages(messages: Flow<GameMessage>) {
    val context = LocalContext.current
    LaunchedEffect(messages) {
        messages.collect { message ->
            val (text, length) = when (message) {
                is GameMessage.NewHighScore ->
                    context.getString(R.string.newhighscore, message.score) to Toast.LENGTH_LONG

                is GameMessage.ScoreUploaded ->
                    context.getString(
                        R.string.scoreupload_ok,
                        message.username
                    ) to Toast.LENGTH_SHORT

                GameMessage.PlungerHint -> context.getString(R.string.plungerhint) to Toast.LENGTH_LONG
                GameMessage.RestartPrompt -> context.getString(R.string.restartprompt) to Toast.LENGTH_SHORT
            }
            Toast.makeText(context, text, length).show()
        }
    }
}

// endregion

private const val BLINK_MS = 500L
private const val MAX_DOME_DP = 112f

