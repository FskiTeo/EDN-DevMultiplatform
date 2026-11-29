package fr.m2.pokequiz.data.local

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import fr.m2.pokequizz.domain.Score
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

class RoomScoreRepositoryTest {
    private val db = Room.inMemoryDatabaseBuilder<PokeQuizDatabase>()
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()
    private val repo = RoomScoreRepository(db.scoreDao())

    @AfterTest
    fun tearDown() = db.close()

    private fun score(pseudo: String, points: Int, seconds: Int) = Score(
        pseudo = pseudo,
        points = points,
        totalTime = seconds.seconds,
        hintsUsed = 1,
        playedAtEpochMs = 42,
    )

    @Test
    fun scoresAreRankedByPointsThenTimeThenId() = runBlocking {
        repo.save(score("A", 30, 40))
        repo.save(score("B", 30, 20))
        repo.save(score("C", 50, 90))
        repo.save(score("D", 30, 20))

        assertEquals(listOf("C", "B", "D", "A"), repo.leaderboard().first().map { it.pseudo })
    }

    @Test
    fun saveReturnsIncrementalIdsAndRoundTripsFields() = runBlocking {
        val first = repo.save(score("A", 10, 1).copy(totalTime = 12_345.milliseconds))
        val second = repo.save(score("B", 5, 1))

        assertEquals(1L, first)
        assertEquals(2L, second)
        val saved = repo.leaderboard().first().first()
        assertEquals(score("A", 10, 1).copy(id = 1, totalTime = 12_345.milliseconds), saved)
    }

    @Test
    fun leaderboardRespectsLimit() = runBlocking {
        repeat(5) { repo.save(score("P$it", it, 10)) }

        assertEquals(3, repo.leaderboard(limit = 3).first().size)
    }

    @Test
    fun bestStreakIsStored() = runBlocking {
        repo.save(score("A", 10, 1).copy(bestStreak = 4))

        assertEquals(4, repo.leaderboard().first().single().bestStreak)
    }

    @Test
    fun clearEmptiesTheLeaderboardWithoutReusingIds() = runBlocking {
        repo.save(score("A", 10, 1))
        repo.clear()
        assertEquals(emptyList(), repo.leaderboard().first())

        assertEquals(2L, repo.save(score("B", 10, 1)))
    }
}
