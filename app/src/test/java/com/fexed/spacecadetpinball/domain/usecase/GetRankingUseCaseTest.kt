package com.fexed.spacecadetpinball.domain.usecase

import com.fexed.spacecadetpinball.domain.model.LeaderboardEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GetRankingUseCaseTest {

    private fun entry(uid: String, normal: Int, cheat: Int = 0) = LeaderboardEntry(
        username = uid,
        uid = uid,
        lastUploadedMillis = 0L,
        normalScore = normal,
        cheatScore = cheat,
    )

    @Test
    fun `players are ranked by score, highest first`() {
        val ranking = buildRanking(
            entries = listOf(entry("a", 10), entry("b", 30), entry("c", 20)),
            cheatBoard = false,
            currentUserId = "c",
        )

        assertEquals(listOf("b", "c", "a"), ranking.players.map { it.entry.uid })
        assertEquals(listOf(1, 2, 3), ranking.players.map { it.rank })
    }

    @Test
    fun `current user position is reported`() {
        val ranking = buildRanking(
            entries = listOf(entry("a", 10), entry("b", 30)),
            cheatBoard = false,
            currentUserId = "a",
        )

        assertEquals(2, ranking.currentUserRank)
        assertEquals(1, ranking.currentUserIndex)
        assertTrue(ranking.players.single { it.isCurrentUser }.entry.uid == "a")
    }

    @Test
    fun `players without a score are dropped but still counted in the total`() {
        val ranking = buildRanking(
            entries = listOf(entry("a", 10, cheat = 0), entry("b", 0, cheat = 5)),
            cheatBoard = true,
            currentUserId = "a",
        )

        assertEquals(listOf("b"), ranking.players.map { it.entry.uid })
        assertEquals(2, ranking.totalPlayers)
        assertNull(ranking.currentUserRank)
    }
}
