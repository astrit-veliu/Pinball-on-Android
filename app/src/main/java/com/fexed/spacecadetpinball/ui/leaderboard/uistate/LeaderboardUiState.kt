package com.fexed.spacecadetpinball.ui.leaderboard.uistate

import com.fexed.spacecadetpinball.ui.leaderboard.model.RankedPlayer


sealed interface LeaderboardUiState {
    data object Loading : LeaderboardUiState
    data class Failed(val message: String?) : LeaderboardUiState
    data class Loaded(
        val players: List<RankedPlayer>,
        val totalPlayers: Int,
        val currentUserRank: Int?,
        val currentUserIndex: Int?,
    ) : LeaderboardUiState
}