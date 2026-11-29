package fr.m2.pokequiz.data

import fr.m2.pokequizz.domain.Score
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds

class InMemoryScoreRepositoryTest {

    private fun score(pseudo: String, points: Int, seconds: Int) = Score(
        pseudo = pseudo,
        points = points,
        totalTime = seconds.seconds,
        hintsUsed = 0,
        playedAtEpochMs = 0,
    )

    @Test
    fun scoresAreRankedByPointsThenTime() = runTest {
        val repo = InMemoryScoreRepository()
        repo.save(score("A", 30, 40))
        repo.save(score("B", 30, 20))
        repo.save(score("C", 50, 90))

        assertEquals(listOf("C", "B", "A"), repo.leaderboard().first().map { it.pseudo })
    }

    @Test
    fun saveAssignsIncrementalIds() = runTest {
        val repo = InMemoryScoreRepository()

        assertEquals(1L, repo.save(score("A", 10, 10)))
        assertEquals(2L, repo.save(score("B", 10, 10)))
    }

    @Test
    fun savedScoresCarryTheirAssignedId() = runTest {
        val repo = InMemoryScoreRepository()
        val id = repo.save(score("A", 10, 10))

        assertEquals(id, repo.leaderboard().first().single().id)
    }

    @Test
    fun leaderboardRespectsLimit() = runTest {
        val repo = InMemoryScoreRepository()
        repeat(5) { repo.save(score("P$it", it, 10)) }

        assertEquals(3, repo.leaderboard(limit = 3).first().size)
    }

    @Test
    fun leaderboardIsEmptyInitially() = runTest {
        assertEquals(emptyList(), InMemoryScoreRepository().leaderboard().first())
    }
}
