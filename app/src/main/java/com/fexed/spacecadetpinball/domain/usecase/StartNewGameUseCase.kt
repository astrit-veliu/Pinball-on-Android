package com.fexed.spacecadetpinball.domain.usecase

import com.fexed.spacecadetpinball.domain.contract.GameInput
import com.fexed.spacecadetpinball.domain.model.GameKey
import com.fexed.spacecadetpinball.domain.repository.SettingsRepository
import com.fexed.spacecadetpinball.domain.util.edit
import javax.inject.Inject

class StartNewGameUseCase @Inject constructor(
    private val input: GameInput,
    private val settingsRepository: SettingsRepository,
) {
    operator fun invoke() {
        input.press(GameKey.NewGame)
        input.release(GameKey.NewGame)
        settingsRepository.edit { it.copy(cheatsUsed = false) }
    }
}
