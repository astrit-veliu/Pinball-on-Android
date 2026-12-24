package com.fexed.spacecadetpinball.domain.contract

interface MusicController {
    fun sync(enabled: Boolean, playing: Boolean, volumePercent: Int)

    fun release()
}
