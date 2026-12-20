package com.fexed.spacecadetpinball.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.fexed.spacecadetpinball.domain.model.GameSettings
import com.fexed.spacecadetpinball.domain.repository.SettingsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

@Singleton
class SharedPrefsSettingsRepository @Inject constructor(
    @ApplicationContext context: Context,
) : SettingsRepository {

    private val prefs: SharedPreferences = context.getSharedPreferences(context.packageName, Context.MODE_PRIVATE)
    private val state = MutableStateFlow(readAll())
    private val lock = Any()

    override val settings: StateFlow<GameSettings> = state.asStateFlow()

    override fun <R> update(transform: (GameSettings) -> Pair<GameSettings, R>): R = synchronized(lock) {
        val previous = state.value
        val (next, result) = transform(previous)
        if (next != previous) {
            persist(previous = previous, next = next)
            state.value = next
        }
        result
    }

    private fun readAll(): GameSettings {
        val defaults = GameSettings()
        return GameSettings(
            username = prefs.getString(KEY_USERNAME, null),
            userId = prefs.getString(KEY_USER_ID, defaults.userId) ?: defaults.userId,
            highScore = prefs.getInt(KEY_HIGH_SCORE, defaults.highScore),
            cheatsUsed = prefs.getBoolean(KEY_CHEATS_USED, defaults.cheatsUsed),
            volume = prefs.getInt(KEY_VOLUME, defaults.volume),
            musicEnabled = prefs.getBoolean(KEY_MUSIC, defaults.musicEnabled),
            fullScreenPlunger = prefs.getBoolean(KEY_FULL_SCREEN_PLUNGER, defaults.fullScreenPlunger),
            plungerPopup = prefs.getBoolean(KEY_PLUNGER_POPUP, defaults.plungerPopup),
            remainingBallsIndicator = prefs.getBoolean(KEY_REMAINING_BALLS, defaults.remainingBallsIndicator),
            shouldShowBottomPlunger = prefs.getBoolean(KEY_SHOW_BOTTOM_PLUNGER, defaults.shouldShowBottomPlunger),
            tiltButtons = prefs.getBoolean(KEY_TILT_BUTTONS, defaults.tiltButtons),
            customFonts = prefs.getBoolean(KEY_CUSTOM_FONTS, defaults.customFonts),
            showControlDeck = prefs.getBoolean(KEY_SHOW_CONTROL_DECK, defaults.showControlDeck),
            showSidePanel = prefs.getBoolean(KEY_SHOW_SIDE_PANEL, defaults.showSidePanel),
            showLedBorder = prefs.getBoolean(KEY_SHOW_LED_BORDER, defaults.showLedBorder),
            boardOnly = prefs.getBoolean(KEY_BOARD_ONLY, defaults.boardOnly),
            stickyTopBar = prefs.getBoolean(KEY_STICKY_TOP_BAR, defaults.stickyTopBar),
            showScore = prefs.getBoolean(KEY_SHOW_SCORE, defaults.showScore),
            showBalls = prefs.getBoolean(KEY_SHOW_BALLS, defaults.showBalls),
            showMission = prefs.getBoolean(KEY_SHOW_MISSION, defaults.showMission),
        )
    }

    private fun persist(previous: GameSettings, next: GameSettings) = prefs.edit {
        if (previous.username != next.username) {
            if (next.username == null) remove(KEY_USERNAME) else putString(KEY_USERNAME, next.username)
        }
        if (previous.userId != next.userId) putString(KEY_USER_ID, next.userId)
        if (previous.highScore != next.highScore) putInt(KEY_HIGH_SCORE, next.highScore)
        if (previous.cheatsUsed != next.cheatsUsed) putBoolean(KEY_CHEATS_USED, next.cheatsUsed)
        if (previous.volume != next.volume) putInt(KEY_VOLUME, next.volume)
        if (previous.musicEnabled != next.musicEnabled) putBoolean(KEY_MUSIC, next.musicEnabled)
        if (previous.fullScreenPlunger != next.fullScreenPlunger) {
            putBoolean(KEY_FULL_SCREEN_PLUNGER, next.fullScreenPlunger)
        }
        if (previous.plungerPopup != next.plungerPopup) putBoolean(KEY_PLUNGER_POPUP, next.plungerPopup)
        if (previous.remainingBallsIndicator != next.remainingBallsIndicator) {
            putBoolean(KEY_REMAINING_BALLS, next.remainingBallsIndicator)
        }
        if (previous.shouldShowBottomPlunger != next.shouldShowBottomPlunger) {
            putBoolean(KEY_SHOW_BOTTOM_PLUNGER, next.shouldShowBottomPlunger)
        }
        if (previous.tiltButtons != next.tiltButtons) putBoolean(KEY_TILT_BUTTONS, next.tiltButtons)
        if (previous.customFonts != next.customFonts) putBoolean(KEY_CUSTOM_FONTS, next.customFonts)
        if (previous.showControlDeck != next.showControlDeck) putBoolean(KEY_SHOW_CONTROL_DECK, next.showControlDeck)
        if (previous.showSidePanel != next.showSidePanel) putBoolean(KEY_SHOW_SIDE_PANEL, next.showSidePanel)
        if (previous.showLedBorder != next.showLedBorder) putBoolean(KEY_SHOW_LED_BORDER, next.showLedBorder)
        if (previous.boardOnly != next.boardOnly) putBoolean(KEY_BOARD_ONLY, next.boardOnly)
        if (previous.stickyTopBar != next.stickyTopBar) putBoolean(KEY_STICKY_TOP_BAR, next.stickyTopBar)
        if (previous.showScore != next.showScore) putBoolean(KEY_SHOW_SCORE, next.showScore)
        if (previous.showBalls != next.showBalls) putBoolean(KEY_SHOW_BALLS, next.showBalls)
        if (previous.showMission != next.showMission) putBoolean(KEY_SHOW_MISSION, next.showMission)
    }

    private companion object {
        const val KEY_USER_ID = "userid"
        const val KEY_USERNAME = "username"
        const val KEY_HIGH_SCORE = "highscore"
        const val KEY_CHEATS_USED = "cheatsused"
        const val KEY_VOLUME = "volume"
        const val KEY_MUSIC = "music"
        const val KEY_FULL_SCREEN_PLUNGER = "fullscreenplunger"
        const val KEY_PLUNGER_POPUP = "plungerPopup"
        const val KEY_REMAINING_BALLS = "remainingballs"
        const val KEY_SHOW_BOTTOM_PLUNGER = "shouldshowbottomplunger"
        const val KEY_TILT_BUTTONS = "tiltbuttons"
        const val KEY_CUSTOM_FONTS = "customfonts"
        const val KEY_SHOW_CONTROL_DECK = "showcontroldeck"
        const val KEY_SHOW_SIDE_PANEL = "showsidepanel"
        const val KEY_SHOW_LED_BORDER = "showledborder"
        const val KEY_BOARD_ONLY = "boardonly"
        const val KEY_STICKY_TOP_BAR = "stickytopbar"
        const val KEY_SHOW_SCORE = "showscore"
        const val KEY_SHOW_BALLS = "showballs"
        const val KEY_SHOW_MISSION = "showmission"
    }
}
