package com.fexed.spacecadetpinball.domain.model


data class GameViewport(val tableAspect: Float, val boardFraction: Float) {
    val boardAspect: Float get() = tableAspect * boardFraction
}
