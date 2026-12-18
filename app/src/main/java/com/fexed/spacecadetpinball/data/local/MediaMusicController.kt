package com.fexed.spacecadetpinball.data.local

import android.content.Context
import android.media.MediaPlayer
import android.util.Log
import com.fexed.spacecadetpinball.domain.contract.MusicController
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MediaMusicController @Inject constructor(
    @ApplicationContext private val context: Context,
) : MusicController {

    private var player: MediaPlayer? = null
    private var prepared = false
    private var wantPlaying = false

    override fun sync(enabled: Boolean, playing: Boolean, volumePercent: Int) {
        if (!enabled) {
            release()
            return
        }
        wantPlaying = playing
        val current = player ?: createPlayer() ?: return
        val volume = volumePercent / PERCENT
        runCatching { current.setVolume(volume, volume) }.onFailure { Log.w(TAG, "setVolume failed", it) }
        applyPlayback(current)
    }

    override fun release() {
        player?.let { current -> runCatching { current.release() } }
        player = null
        prepared = false
    }

    private fun createPlayer(): MediaPlayer? = try {
        MediaPlayer().also { created ->
            context.assets.openFd(MUSIC_ASSET).use { created.setDataSource(it) }
            created.isLooping = true
            created.setOnPreparedListener {
                prepared = true
                applyPlayback(it)
            }
            created.setOnErrorListener { _, what, extra ->
                Log.w(TAG, "MediaPlayer error $what/$extra")
                release()
                true
            }
            player = created
            created.prepareAsync()
        }
    } catch (error: Exception) {
        Log.w(TAG, "Unable to start music", error)
        release()
        null
    }

    private fun applyPlayback(current: MediaPlayer) {
        if (!prepared) return
        runCatching {
            if (wantPlaying && !current.isPlaying) current.start()
            if (!wantPlaying && current.isPlaying) current.pause()
        }.onFailure { Log.w(TAG, "Playback state change failed", it) }
    }

    private companion object {
        const val TAG = "MusicController"
        const val MUSIC_ASSET = "PINBALL.mp3"
        const val PERCENT = 100f
    }
}
