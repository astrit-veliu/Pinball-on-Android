package com.fexed.spacecadetpinball.data.nativebridge

import android.util.Log
import com.fexed.spacecadetpinball.domain.contract.GameSession
import com.fexed.spacecadetpinball.domain.model.GameEvent
import com.fexed.spacecadetpinball.domain.model.GameHud
import com.fexed.spacecadetpinball.domain.model.GameState
import com.fexed.spacecadetpinball.domain.model.GameViewport
import com.fexed.spacecadetpinball.domain.model.TextSlot
import com.fexed.spacecadetpinball.domain.repository.SettingsRepository
import com.fexed.spacecadetpinball.domain.usecase.PresentHighScoreUseCase
import com.fexed.spacecadetpinball.domain.util.edit
import java.util.concurrent.atomic.AtomicInteger
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Receives the native game's callbacks (always on the native thread) and turns them into
 * thread-safe state and events. It makes no business decisions: those live in use cases.
 */
@Singleton
class NativeGameSession @Inject constructor(
    private val registry: GameHostRegistry,
    private val textSync: NativeTextSync,
    private val settingsRepository: SettingsRepository,
    private val presentHighScore: PresentHighScoreUseCase,
) : GameSession, NativeCallbackHandler {

    private val hudState = MutableStateFlow(GameHud())
    private val readyState = MutableStateFlow(false)
    private val viewportState = MutableStateFlow<GameViewport?>(null)
    private val eventFlow = MutableSharedFlow<GameEvent>(extraBufferCapacity = EVENT_BUFFER)
    private val gameCount = AtomicInteger()

    override val hud: StateFlow<GameHud> = hudState.asStateFlow()
    override val ready: StateFlow<Boolean> = readyState.asStateFlow()
    override val viewport: StateFlow<GameViewport?> = viewportState.asStateFlow()
    override val events: SharedFlow<GameEvent> = eventFlow.asSharedFlow()
    override val gamesInSession: Int get() = gameCount.get()

    init {
        // A newly attached host means a new native game: forget the previous one's state.
        registry.doOnBind {
            readyState.value = false
            hudState.value = GameHud()
        }
    }

    override fun syncWithNative() {
        val host = registry.host ?: return
        runCatching {
            val cheats = host.readCheatsUsed()
            settingsRepository.edit { it.copy(cheatsUsed = cheats) }
            val tableAspect = host.readViewportAspect()
            val boardFraction = host.readBoardFraction()
            viewportState.value = if (tableAspect > 0f && boardFraction > 0f) {
                GameViewport(tableAspect = tableAspect, boardFraction = boardFraction)
            } else {
                null
            }
        }.onFailure { Log.w(TAG, "Unable to read native state", it) }
    }

    override fun onStateChanged(state: Int) {
        registry.host?.let { host ->
            host.applyVolume(settingsRepository.settings.value.volume)
            textSync.push(host)
        }
        when (state) {
            GameState.RUNNING -> {
                gameCount.incrementAndGet()
                publish(GameEvent.LevelStarted)
                syncWithNative()
            }
            GameState.FINISHED -> publish(GameEvent.LevelFinished)
        }
    }

    override fun onBallInPlungerChanged(inPlunger: Boolean) {
        hudState.update { it.copy(ballInPlunger = inPlunger) }
    }

    override fun onHighScorePresented(score: Int) = presentHighScore(score, publish = ::publish)

    override fun onHighScoreRequested(): Int = settingsRepository.settings.value.highScore

    override fun onRemainingBalls(balls: Int) {
        hudState.update { it.copy(remainingBalls = balls) }
    }

    override fun onStringPresented(text: String, slot: Int) {
        val flattened = text.replace('\n', ' ')
        hudState.update { if (slot == TextSlot.MISSION) it.copy(mission = flattened) else it.copy(info = flattened) }
    }

    override fun onTextCleared(slot: Int) = onStringPresented(text = "", slot = slot)

    override fun onScorePosted(score: Int) {
        hudState.update { it.copy(score = score) }
    }

    override fun onBallCount(count: Int) {
        hudState.update { it.copy(ballCount = count) }
    }

    override fun onCheatsUsed() {
        settingsRepository.edit { it.copy(cheatsUsed = true) }
        publish(GameEvent.CheatUsed)
    }

    override fun onGameReady() {
        readyState.value = true
    }

    private fun publish(event: GameEvent) {
        eventFlow.tryEmit(event)
    }

    private companion object {
        const val TAG = "NativeGameSession"
        const val EVENT_BUFFER = 16
    }
}
