package com.fexed.spacecadetpinball.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fexed.spacecadetpinball.domain.contract.AppInfoProvider
import com.fexed.spacecadetpinball.domain.contract.GameInput
import com.fexed.spacecadetpinball.domain.model.AppInfo
import com.fexed.spacecadetpinball.domain.model.GameSettings
import com.fexed.spacecadetpinball.domain.model.UpdateStatus
import com.fexed.spacecadetpinball.domain.repository.SettingsRepository
import com.fexed.spacecadetpinball.domain.usecase.CheckForUpdateUseCase
import com.fexed.spacecadetpinball.domain.usecase.UploadScoreUseCase
import com.fexed.spacecadetpinball.domain.util.edit
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    appInfoProvider: AppInfoProvider,
    private val checkForUpdate: CheckForUpdateUseCase,
    private val uploadScore: UploadScoreUseCase,
    private val input: GameInput,
) : ViewModel() {

    val settings: StateFlow<GameSettings> = settingsRepository.settings
    val appInfo: AppInfo = appInfoProvider.appInfo

    private val updateState = MutableStateFlow<UpdateStatus>(UpdateStatus.Unknown)
    val update: StateFlow<UpdateStatus> = updateState.asStateFlow()

    init {
        // Keep the leaderboard entry fresh whenever settings are opened.
        viewModelScope.launch { uploadScore() }
        viewModelScope.launch { updateState.value = checkForUpdate() }
    }

    fun edit(transform: (GameSettings) -> GameSettings) = settingsRepository.edit(transform)

    /** Turning the full-screen plunger off makes the game show the bottom plunger panel next time. */
    fun setFullScreenPlunger(enabled: Boolean) = settingsRepository.edit { current ->
        current.copy(
            fullScreenPlunger = enabled,
            shouldShowBottomPlunger = current.shouldShowBottomPlunger || !enabled,
        )
    }

    fun enterCheat(code: String) = input.type(code)
}
