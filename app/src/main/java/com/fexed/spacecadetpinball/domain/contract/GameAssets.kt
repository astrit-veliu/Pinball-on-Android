package com.fexed.spacecadetpinball.domain.contract

/** Makes the bundled game data available to the native game. */
interface GameAssets {
    fun ensureInstalled(): Result<Unit>
}
