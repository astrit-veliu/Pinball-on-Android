package com.fexed.spacecadetpinball.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fexed.spacecadetpinball.BuildConfig
import com.fexed.spacecadetpinball.domain.UploadScoreUseCase
import com.fexed.spacecadetpinball.domain.contract.GameInput
import com.fexed.spacecadetpinball.domain.model.GameSettings
import com.fexed.spacecadetpinball.domain.repository.ReleaseRepository
import com.fexed.spacecadetpinball.domain.repository.SettingsRepository
import com.fexed.spacecadetpinball.domain.util.edit
import com.fexed.spacecadetpinball.ui.settings.model.UpdateState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch


@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val releases: ReleaseRepository,
    private val uploadScore: UploadScoreUseCase,
    private val input: GameInput
) : ViewModel() {

    val settings: StateFlow<GameSettings> = settingsRepository.settings

    private val updateState = MutableStateFlow<UpdateState>(UpdateState.Unknown)
    val update: StateFlow<UpdateState> = updateState.asStateFlow()

    init {
        viewModelScope.launch { uploadScore() }
        viewModelScope.launch {
            releases.latest().onSuccess { release ->
                updateState.value = if (release.tag == BuildConfig.VERSION_NAME) {
                    UpdateState.UpToDate
                } else {
                    UpdateState.Available(tag = release.tag, downloadUrl = release.downloadUrl)
                }
            }
        }
    }

    fun edit(transform: (GameSettings) -> GameSettings) = settingsRepository.edit(transform)

    fun setFullScreenPlunger(enabled: Boolean) = settingsRepository.edit { current ->
        current.copy(
            fullScreenPlunger = enabled,
            shouldShowBottomPlunger = current.shouldShowBottomPlunger || !enabled,
        )
    }

    fun enterCheat(code: String) = input.type(code)
}
