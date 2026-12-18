package com.fexed.spacecadetpinball.ui.leaderboard

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fexed.spacecadetpinball.domain.model.LeaderboardEntry
import com.fexed.spacecadetpinball.domain.repository.LeaderboardRepository
import com.fexed.spacecadetpinball.domain.repository.SettingsRepository
import com.fexed.spacecadetpinball.ui.leaderboard.model.RankedPlayer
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
    private val repository: LeaderboardRepository,
    private val settings: SettingsRepository
) : ViewModel() {

    val isCheatBoard: Boolean = savedStateHandle[ARG_CHEAT] ?: false

    private val state = MutableStateFlow<LeaderboardUiState>(LeaderboardUiState.Loading)
    val uiState: StateFlow<LeaderboardUiState> = state.asStateFlow()

    init {
        viewModelScope.launch {
            state.value = repository.fetchRanking().fold(
                onSuccess = ::rank,
                onFailure = { LeaderboardUiState.Failed(it.message) },
            )
        }
    }

    private fun rank(entries: List<LeaderboardEntry>): LeaderboardUiState.Loaded {
        val currentUserId = settings.settings.value.userId
        val players = entries
            .map { it to if (isCheatBoard) it.cheatScore else it.normalScore }
            .filter { (_, score) -> score > 0 }
            .sortedByDescending { (_, score) -> score }
            .mapIndexed { index, (entry, score) ->
                RankedPlayer(
                    rank = index + 1,
                    entry = entry,
                    score = score,
                    isCurrentUser = entry.uid == currentUserId
                )
            }
        val currentUserIndex = players.indexOfFirst { it.isCurrentUser }.takeIf { it >= 0 }
        return LeaderboardUiState.Loaded(
            players = players,
            totalPlayers = entries.size,
            currentUserRank = currentUserIndex?.let { players[it].rank },
            currentUserIndex = currentUserIndex,
        )
    }

    companion object {
        const val ARG_CHEAT = "cheat"
    }
}
