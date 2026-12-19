package com.fexed.spacecadetpinball.ui.game.model

/** Which optional cabinet parts are shown. Hidden parts give their room back to the playfield. */
data class CabinetOptions(
    val showDeck: Boolean = true,
    val showSidePanel: Boolean = true,
)
