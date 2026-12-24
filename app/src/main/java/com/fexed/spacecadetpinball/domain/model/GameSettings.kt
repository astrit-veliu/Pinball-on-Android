package com.fexed.spacecadetpinball.domain.model

import com.fexed.spacecadetpinball.domain.util.DomainConstants.UNREGISTERED_USER_ID
import com.fexed.spacecadetpinball.domain.util.DomainConstants.DEFAULT_PLAYER_NAME

data class GameSettings(
    val username: String? = null,
    val userId: String = UNREGISTERED_USER_ID,
    val highScore: Int = 0,
    val cheatsUsed: Boolean = false,
    val volume: Int = 100,
    val musicEnabled: Boolean = true,
    val fullScreenPlunger: Boolean = true,
    val plungerPopup: Boolean = true,
    val remainingBallsIndicator: Boolean = false,
    val shouldShowBottomPlunger: Boolean = false,
    val tiltButtons: Boolean = true,
    val customFonts: Boolean = true,
    val showControlDeck: Boolean = true,
    val showSidePanel: Boolean = true,
    val showLedBorder: Boolean = true,
    val boardOnly: Boolean = true,
    val stickyTopBar: Boolean = true,
    val showScore: Boolean = true,
    val showBalls: Boolean = true,
    val showMission: Boolean = true,
) {
    val playerName: String get() = username ?: DEFAULT_PLAYER_NAME
}
