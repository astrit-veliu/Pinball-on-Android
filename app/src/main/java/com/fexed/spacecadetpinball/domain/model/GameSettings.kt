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
    /** Bottom control deck of the cabinet (stacked layout). */
    val showControlDeck: Boolean = true,
    /** Right control panel of the cabinet (side layout). */
    val showSidePanel: Boolean = true,
    /** Moving-dots LED border around the playfield. */
    val showLedBorder: Boolean = true,
) {
    val playerName: String get() = username ?: DEFAULT_PLAYER_NAME
}