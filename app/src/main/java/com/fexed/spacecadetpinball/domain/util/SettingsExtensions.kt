package com.fexed.spacecadetpinball.domain.util

import com.fexed.spacecadetpinball.domain.model.GameSettings
import com.fexed.spacecadetpinball.domain.repository.SettingsRepository

fun SettingsRepository.edit(transform: (GameSettings) -> GameSettings) {
    update { current -> transform(current) to Unit }
}
