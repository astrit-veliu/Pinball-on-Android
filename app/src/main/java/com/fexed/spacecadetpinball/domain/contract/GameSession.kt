package com.fexed.spacecadetpinball.domain.contract

import com.fexed.spacecadetpinball.domain.model.GameEvent
import com.fexed.spacecadetpinball.domain.model.GameHud
import com.fexed.spacecadetpinball.domain.model.GameViewport
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

interface GameSession {

    val hud: StateFlow<GameHud>

    val ready: StateFlow<Boolean>

    val viewport: StateFlow<GameViewport?>

    val events: SharedFlow<GameEvent>

    val gamesInSession: Int

    fun syncWithNative()
}
