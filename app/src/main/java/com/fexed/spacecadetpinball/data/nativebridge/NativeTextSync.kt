package com.fexed.spacecadetpinball.data.nativebridge

import android.content.Context
import com.fexed.spacecadetpinball.R
import com.fexed.spacecadetpinball.domain.contract.GameHost
import com.fexed.spacecadetpinball.domain.repository.SettingsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NativeTextSync @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settingsRepository: SettingsRepository,
) {
    fun push(host: GameHost) {
        val ids = context.resources.getIntArray(R.array.gametexts_idxs)
        val texts = context.resources.getStringArray(R.array.gametexts_strings)
        for ((id, text) in ids.zip(texts)) {
            host.applyString(id = id, text = text)
        }
        host.applyString(id = PLAYER_NAME_STRING_ID, text = settingsRepository.settings.value.playerName)
    }

    private companion object {
        // id of the player name in the game string table
        const val PLAYER_NAME_STRING_ID = 26
    }
}
