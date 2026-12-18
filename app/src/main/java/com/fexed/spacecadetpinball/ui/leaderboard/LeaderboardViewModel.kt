package com.fexed.spacecadetpinball.ui.leaderboard

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fexed.spacecadetpinball.domain.usecase.GetRankingUseCase
import com.fexed.spacecadetpinball.ui.leaderboard.uistate.LeaderboardUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class LeaderboardViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getRanking: GetRankingUseCase,
) : ViewModel() {

    val isCheatBoard: Boolean = savedStateHandle[ARG_CHEAT] ?: false

    private val state = MutableStateFlow<LeaderboardUiState>(LeaderboardUiState.Loading)
    val uiState: StateFlow<LeaderboardUiState> = state.asStateFlow()

    init {
        viewModelScope.launch {
            state.value = getRanking(cheatBoard = isCheatBoard).fold(
                onSuccess = { ranking ->
                    LeaderboardUiState.Loaded(
                        players = ranking.players,
                        totalPlayers = ranking.totalPlayers,
                        currentUserRank = ranking.currentUserRank,
                        currentUserIndex = ranking.currentUserIndex,
                    )
                },
                onFailure = { LeaderboardUiState.Failed(it.message) },
            )
        }
    }

    companion object {
        const val ARG_CHEAT = "cheat"
    }
}
