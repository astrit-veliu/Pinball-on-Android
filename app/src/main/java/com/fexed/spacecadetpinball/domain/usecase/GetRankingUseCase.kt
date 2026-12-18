package com.fexed.spacecadetpinball.domain.usecase

import com.fexed.spacecadetpinball.domain.model.LeaderboardEntry
import com.fexed.spacecadetpinball.domain.model.RankedPlayer
import com.fexed.spacecadetpinball.domain.model.Ranking
import com.fexed.spacecadetpinball.domain.repository.LeaderboardRepository
import com.fexed.spacecadetpinball.domain.repository.SettingsRepository
import javax.inject.Inject

class GetRankingUseCase @Inject constructor(
    private val repository: LeaderboardRepository,
    private val settingsRepository: SettingsRepository,
) {
    suspend operator fun invoke(cheatBoard: Boolean): Result<Ranking> =
        repository.fetchRanking().map { entries ->
            buildRanking(
                entries = entries,
                cheatBoard = cheatBoard,
                currentUserId = settingsRepository.settings.value.userId,
            )
        }
}

/** Ranks players by the board's score (highest first), dropping those without a score. */
fun buildRanking(entries: List<LeaderboardEntry>, cheatBoard: Boolean, currentUserId: String): Ranking {
    val players = entries
        .map { it to if (cheatBoard) it.cheatScore else it.normalScore }
        .filter { (_, score) -> score > 0 }
        .sortedByDescending { (_, score) -> score }
        .mapIndexed { index, (entry, score) ->
            RankedPlayer(rank = index + 1, entry = entry, score = score, isCurrentUser = entry.uid == currentUserId)
        }
    val currentUserIndex = players.indexOfFirst { it.isCurrentUser }.takeIf { it >= 0 }
    return Ranking(
        players = players,
        totalPlayers = entries.size,
        currentUserRank = currentUserIndex?.let { players[it].rank },
        currentUserIndex = currentUserIndex,
    )
}
