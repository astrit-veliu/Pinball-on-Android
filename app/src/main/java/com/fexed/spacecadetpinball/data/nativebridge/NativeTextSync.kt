package com.fexed.spacecadetpinball.data.nativebridge

import android.content.Context
import com.fexed.spacecadetpinball.R
import com.fexed.spacecadetpinball.domain.contract.GameHost
import com.fexed.spacecadetpinball.domain.repository.SettingsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** Pushes the localized texts and the player's name into the native game's string table. */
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
        /** Id of the "player name" slot in the game's string table (see pinball::set_rc_string). */
        const val PLAYER_NAME_STRING_ID = 26
    }
}
