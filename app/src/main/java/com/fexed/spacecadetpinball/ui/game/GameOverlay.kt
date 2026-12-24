package com.fexed.spacecadetpinball.ui.game

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalDensity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fexed.spacecadetpinball.domain.model.GameKey
import com.fexed.spacecadetpinball.domain.model.GameViewport
import com.fexed.spacecadetpinball.ui.game.composable.BootScreen
import com.fexed.spacecadetpinball.ui.game.composable.CabinetFrame
import com.fexed.spacecadetpinball.ui.game.composable.CompactCabinet
import com.fexed.spacecadetpinball.ui.game.composable.FloatingHud
import com.fexed.spacecadetpinball.ui.game.composable.GameMessages
import com.fexed.spacecadetpinball.ui.game.composable.SidedCabinet
import com.fexed.spacecadetpinball.ui.game.composable.StackedCabinet
import com.fexed.spacecadetpinball.ui.game.composable.holdKey
import com.fexed.spacecadetpinball.ui.game.model.CabinetLayout
import com.fexed.spacecadetpinball.ui.game.model.CabinetOptions
import com.fexed.spacecadetpinball.ui.game.model.CabinetState
import com.fexed.spacecadetpinball.ui.theme.ArcadeMono
import com.fexed.spacecadetpinball.ui.theme.BauhausFontFamily

@Composable
fun GameOverlay(
    viewModel: GameViewModel,
    onOpenSettings: () -> Unit,
    onPlayfieldChanged: (playfield: Rect, boardFraction: Float) -> Unit,
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val viewport by viewModel.viewport.collectAsStateWithLifecycle()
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

        // no viewport reported means the game stretches, so use the screen shape
        val effectiveViewport = viewport
            ?: if (ready && container.height > 0f) {
                GameViewport(tableAspect = container.width / container.height, boardFraction = 1f)
            } else {
                null
            }
        // without "table only" the game screen is shown whole
        val shownViewport = effectiveViewport?.let { if (settings.boardOnly) it else it.copy(boardFraction = 1f) }
        val boardAspect = shownViewport?.boardAspect
        val boardFraction = shownViewport?.boardFraction ?: 1f
        val options = CabinetOptions(
            showDeck = settings.showControlDeck,
            showSidePanel = settings.showSidePanel,
            showBorder = settings.showLedBorder,
            showTopBar = settings.stickyTopBar,
        )
        val layout = remember(container, boardAspect, density, options) {
            planCabinet(container = container, aspect = boardAspect, density = density, options = options)
        }
        // no plunger button on screen: a touch anywhere launches the ball
        val plungerButtonVisible = when (layout) {
            CabinetLayout.Booting -> false
            is CabinetLayout.Stacked -> layout.deck != null
            is CabinetLayout.Sided -> layout.right != null
            is CabinetLayout.Compact -> true
        }
        LaunchedEffect(plungerButtonVisible) { viewModel.setPlungerButtonVisible(plungerButtonVisible) }
        LaunchedEffect(layout.playfield, boardFraction) { currentOnPlayfieldChanged(layout.playfield, boardFraction) }

        var leftHeld by remember { mutableStateOf(false) }
        var rightHeld by remember { mutableStateOf(false) }
        val state = CabinetState(
            actions = viewModel,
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
                    .holdKey(key = GameKey.LeftFlipper, actions = viewModel) { leftHeld = it },
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .holdKey(key = GameKey.RightFlipper, actions = viewModel) { rightHeld = it },
            )
        }

        if (plungerOverlayVisible) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .holdKey(key = GameKey.Plunger, actions = viewModel)
            )
        }

        CabinetFrame(layout = layout, animateLights = !paused, showBorder = settings.showLedBorder)

        when (layout) {
            CabinetLayout.Booting -> BootScreen(font = state.font)
            is CabinetLayout.Stacked -> StackedCabinet(layout = layout, state = state)
            is CabinetLayout.Sided -> SidedCabinet(layout = layout, state = state)
            is CabinetLayout.Compact -> CompactCabinet(state = state)
        }

        if (!settings.stickyTopBar && (layout is CabinetLayout.Stacked || layout is CabinetLayout.Sided)) {
            FloatingHud(playfield = layout.playfield, state = state)
        }
    }
}
