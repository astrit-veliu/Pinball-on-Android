package com.fexed.spacecadetpinball.data.nativebridge

import android.content.Context
import android.util.Log
import com.fexed.spacecadetpinball.R
import com.fexed.spacecadetpinball.di.ApplicationScope
import com.fexed.spacecadetpinball.domain.PostHighScoreUseCase
import com.fexed.spacecadetpinball.domain.UploadScoreUseCase
import com.fexed.spacecadetpinball.domain.contract.Analytics
import com.fexed.spacecadetpinball.domain.contract.GameHost
import com.fexed.spacecadetpinball.domain.contract.GameSession
import com.fexed.spacecadetpinball.domain.model.AnalyticsEvent
import com.fexed.spacecadetpinball.domain.model.GameEvent
import com.fexed.spacecadetpinball.domain.model.GameHud
import com.fexed.spacecadetpinball.domain.model.GameState
import com.fexed.spacecadetpinball.domain.model.TextSlot
import com.fexed.spacecadetpinball.domain.repository.SettingsRepository
import com.fexed.spacecadetpinball.domain.util.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.atomic.AtomicInteger
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


@Singleton
class NativeGameSession @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settingsRepository: SettingsRepository,
    private val postHighScore: PostHighScoreUseCase,
    private val uploadScore: UploadScoreUseCase,
    private val analytics: Analytics,
    @ApplicationScope private val scope: CoroutineScope,
) : GameSession, NativeCallbackHandler {

    private val hudState = MutableStateFlow(GameHud())
    private val readyState = MutableStateFlow(false)
    private val aspectState = MutableStateFlow<Float?>(null)
    private val eventFlow = MutableSharedFlow<GameEvent>(extraBufferCapacity = EVENT_BUFFER)
    private val gameCount = AtomicInteger()

    @Volatile
    private var host: GameHost? = null

    override val hud: StateFlow<GameHud> = hudState.asStateFlow()
    override val ready: StateFlow<Boolean> = readyState.asStateFlow()
    override val viewportAspect: StateFlow<Float?> = aspectState.asStateFlow()
    override val events: SharedFlow<GameEvent> = eventFlow.asSharedFlow()
    override val gamesInSession: Int get() = gameCount.get()

    fun install() {
        NativeCallbacks.handler = this
        scope.launch(Dispatchers.Main.immediate) {
            combine(
                settingsRepository.settings.map { it.volume }.distinctUntilChanged(),
                readyState,
            ) { volume, isReady -> volume.takeIf { isReady } }
                .filterNotNull()
                .collect { volume -> runCatching { host?.applyVolume(volume) } }
        }
    }

    fun bind(host: GameHost) {
        this.host = host
        readyState.value = false
        hudState.value = GameHud()
    }

    fun unbind(host: GameHost) {
        if (this.host === host) this.host = null
    }

    override fun syncWithNative() {
        val activeHost = host ?: return
        runCatching {
            val cheats = activeHost.readCheatsUsed()
            settingsRepository.edit { it.copy(cheatsUsed = cheats) }
            aspectState.value = activeHost.readViewportAspect().takeIf { it > 0f }
        }.onFailure { Log.w(TAG, "Unable to read native state", it) }
    }

    override fun onStateChanged(state: Int) {
        host?.let { activeHost ->
            val settings = settingsRepository.settings.value
            activeHost.applyVolume(settings.volume)
            pushTranslations(activeHost)
            activeHost.applyString(id = PLAYER_NAME_STRING_ID, text = settings.playerName)
        }
        when (state) {
            GameState.RUNNING -> {
                gameCount.incrementAndGet()
                analytics.log(AnalyticsEvent.LevelStart)
                syncWithNative()
            }
            GameState.FINISHED -> analytics.log(AnalyticsEvent.LevelEnd)
        }
    }

    override fun onBallInPlungerChanged(inPlunger: Boolean) {
        hudState.update { it.copy(ballInPlunger = inPlunger) }
    }

    override fun onHighScorePresented(score: Int) {
        val personalBest = postHighScore(score)
        eventFlow.tryEmit(GameEvent.HighScorePresented(score = score, isPersonalBest = personalBest))
        if (personalBest) analytics.log(AnalyticsEvent.PostScore(score))

        if (settingsRepository.settings.value.highScore > 0) {
            scope.launch {
                uploadScore()?.onSuccess { eventFlow.emit(GameEvent.ScoreUploaded(it.username)) }
            }
        }
    }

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
        analytics.log(AnalyticsEvent.CheatUsed)
    }

    override fun onGameReady() {
        readyState.value = true
    }

    private fun pushTranslations(activeHost: GameHost) {
        val ids = context.resources.getIntArray(R.array.gametexts_idxs)
        val texts = context.resources.getStringArray(R.array.gametexts_strings)
        for ((id, text) in ids.zip(texts)) {
            activeHost.applyString(id = id, text = text)
        }
    }

    private companion object {
        const val TAG = "NativeGameSession"
        const val EVENT_BUFFER = 16

        const val PLAYER_NAME_STRING_ID = 26
    }
}
