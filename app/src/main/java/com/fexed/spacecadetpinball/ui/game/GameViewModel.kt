package com.fexed.spacecadetpinball.ui.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fexed.spacecadetpinball.domain.GameKey
import com.fexed.spacecadetpinball.domain.contract.Analytics
import com.fexed.spacecadetpinball.domain.contract.GameInput
import com.fexed.spacecadetpinball.domain.contract.GameSession
import com.fexed.spacecadetpinball.domain.contract.MusicController
import com.fexed.spacecadetpinball.domain.model.AnalyticsEvent
import com.fexed.spacecadetpinball.domain.model.GameEvent
import com.fexed.spacecadetpinball.domain.model.GameHud
import com.fexed.spacecadetpinball.domain.model.GameSettings
import com.fexed.spacecadetpinball.domain.repository.SettingsRepository
import com.fexed.spacecadetpinball.domain.util.edit
import com.fexed.spacecadetpinball.ui.game.model.AudioState
import com.fexed.spacecadetpinball.ui.game.model.GameMessage
import com.fexed.spacecadetpinball.ui.util.collectLatestVisible
import dagger.hilt.android.lifecycle.HiltViewModel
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
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds


@HiltViewModel
class GameViewModel @Inject constructor(
    private val session: GameSession,
    private val settingsRepository: SettingsRepository,
    private val input: GameInput,
    private val music: MusicController,
    private val analytics: Analytics
) : ViewModel() {

    val hud: StateFlow<GameHud> = session.hud
    val settings: StateFlow<GameSettings> = settingsRepository.settings
    val viewportAspect: StateFlow<Float?> = session.viewportAspect
    val ready: StateFlow<Boolean> = session.ready

    private val pausedState = MutableStateFlow(false)
    val paused: StateFlow<Boolean> = pausedState.asStateFlow()

    private val foreground = MutableStateFlow(false)
    private val messageChannel = Channel<GameMessage>(Channel.BUFFERED)
    val messages: Flow<GameMessage> = messageChannel.receiveAsFlow()

    val plungerOverlayVisible: StateFlow<Boolean> = combine(
        hud.map { it.ballInPlunger },
        settings.map { it.fullScreenPlunger },
    ) { ballInPlunger, fullScreen -> ballInPlunger && fullScreen }
        .distinctUntilChanged()
        .stateIn(scope = viewModelScope, started = SharingStarted.Eagerly, initialValue = false)

    init {
        analytics.log(AnalyticsEvent.AppOpen)
        observeAudio()
        observePlunger()
        observeGameEvents()
    }

    fun press(key: GameKey) = input.press(key.keyCode)

    fun release(key: GameKey) = input.release(key.keyCode)

    fun togglePause() = pausedState.update { !it }

    fun onReplayClick() {
        messageChannel.trySend(GameMessage.RestartPrompt)
    }

    fun onReplayLongClick() {
        input.press(GameKey.NewGame.keyCode)
        input.release(GameKey.NewGame.keyCode)
        settingsRepository.edit { it.copy(cheatsUsed = false) }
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
            combine(settings, pausedState, foreground) { current, paused, inForeground ->
                AudioState(
                    enabled = current.musicEnabled,
                    playing = inForeground && !paused,
                    volumePercent = current.volume,
                )
            }.distinctUntilChanged().collect { audio ->
                music.sync(enabled = audio.enabled, playing = audio.playing, volumePercent = audio.volumePercent)
            }
        }
    }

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
                }
            }
        }
    }

    private companion object {
        const val PLUNGER_HINT_DELAY_MS = 3_000L
    }
}