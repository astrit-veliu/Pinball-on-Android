package com.fexed.spacecadetpinball.domain.contract

interface GameAssets {
    fun ensureInstalled(): Result<Unit>
}
