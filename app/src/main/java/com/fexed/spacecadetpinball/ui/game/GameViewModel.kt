package com.fexed.spacecadetpinball.ui.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fexed.spacecadetpinball.domain.contract.Analytics
import com.fexed.spacecadetpinball.domain.contract.GameInput
import com.fexed.spacecadetpinball.domain.contract.GameSession
import com.fexed.spacecadetpinball.domain.contract.MusicController
import com.fexed.spacecadetpinball.domain.model.AnalyticsEvent
import com.fexed.spacecadetpinball.domain.model.GameEvent
import com.fexed.spacecadetpinball.domain.model.GameHud
import com.fexed.spacecadetpinball.domain.model.GameKey
import com.fexed.spacecadetpinball.domain.model.GameSettings
import com.fexed.spacecadetpinball.domain.model.GameViewport
import com.fexed.spacecadetpinball.domain.repository.SettingsRepository
import com.fexed.spacecadetpinball.domain.usecase.ObserveAudioStateUseCase
import com.fexed.spacecadetpinball.domain.usecase.StartNewGameUseCase
import com.fexed.spacecadetpinball.ui.game.model.CabinetActions
import com.fexed.spacecadetpinball.ui.game.model.GameMessage
import com.fexed.spacecadetpinball.ui.util.collectLatestVisible
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Presentation state and actions for the game screen. Business rules live in use cases. */
@HiltViewModel
class GameViewModel @Inject constructor(
    private val session: GameSession,
    settingsRepository: SettingsRepository,
    private val input: GameInput,
    private val music: MusicController,
    private val analytics: Analytics,
    private val startNewGame: StartNewGameUseCase,
    observeAudioState: ObserveAudioStateUseCase,
) : ViewModel(), CabinetActions {

    val hud: StateFlow<GameHud> = session.hud
    val settings: StateFlow<GameSettings> = settingsRepository.settings
    val viewport: StateFlow<GameViewport?> = session.viewport
    val ready: StateFlow<Boolean> = session.ready

    private val pausedState = MutableStateFlow(false)
    val paused: StateFlow<Boolean> = pausedState.asStateFlow()

    private val foreground = MutableStateFlow(false)

    private val messageChannel = Channel<GameMessage>(Channel.BUFFERED)
    val messages: Flow<GameMessage> = messageChannel.receiveAsFlow()

    private val plungerButtonVisible = MutableStateFlow(true)

    /**
     * Full-screen plunger touch area: shown while the ball waits in the plunger, if enabled or if
     * the cabinet currently has no plunger button to use instead.
     */
    val plungerOverlayVisible: StateFlow<Boolean> = combine(
        hud.map { it.ballInPlunger },
        settings.map { it.fullScreenPlunger },
        plungerButtonVisible,
    ) { ballInPlunger, fullScreen, buttonVisible -> ballInPlunger && (fullScreen || !buttonVisible) }
        .distinctUntilChanged()
        .stateIn(scope = viewModelScope, started = SharingStarted.Eagerly, initialValue = false)

    private val audioState = observeAudioState(paused = pausedState, foreground = foreground)

    init {
        analytics.log(AnalyticsEvent.AppOpen)
        observeAudio()
        observePlunger()
        observeGameEvents()
    }

    override fun press(key: GameKey) = input.press(key)

    override fun release(key: GameKey) = input.release(key)

    override fun togglePause() = pausedState.update { !it }

    override fun onReplayClick() {
        messageChannel.trySend(GameMessage.RestartPrompt)
    }

    override fun onReplayLongClick() = startNewGame()

    fun setPlungerButtonVisible(visible: Boolean) {
        plungerButtonVisible.value = visible
    }

    fun onResume() {
        foreground.value = true
        session.syncWithNative()
    }

    fun onPause() {
        foreground.value = false
    }

    fun onStop() = analytics.log(AnalyticsEvent.GamesPerSession(session.gamesInSession))

    override fun onCleared() = music.release()

    private fun observeAudio() {
        viewModelScope.launch {
            audioState.collect { audio ->
                music.sync(enabled = audio.enabled, playing = audio.playing, volumePercent = audio.volumePercent)
            }
        }
    }

    /** If the ball stays in the plunger, hint how to launch it (cancelled when it leaves). */
    private fun observePlunger() {
        viewModelScope.launch {
            plungerOverlayVisible.collectLatestVisible {
                delay(PLUNGER_HINT_DELAY_MS.milliseconds)
                if (settings.value.plungerPopup) messageChannel.trySend(GameMessage.PlungerHint)
            }
        }
    }

    private fun observeGameEvents() {
        viewModelScope.launch {
            session.events.collect { event ->
                when (event) {
                    is GameEvent.HighScorePresented ->
                        if (event.isPersonalBest) messageChannel.trySend(GameMessage.NewHighScore(event.score))
                    is GameEvent.ScoreUploaded -> messageChannel.trySend(GameMessage.ScoreUploaded(event.username))
                    GameEvent.LevelStarted, GameEvent.LevelFinished, GameEvent.CheatUsed -> Unit
                }
            }
        }
    }

    private companion object {
        const val PLUNGER_HINT_DELAY_MS = 3_000L
    }
}
