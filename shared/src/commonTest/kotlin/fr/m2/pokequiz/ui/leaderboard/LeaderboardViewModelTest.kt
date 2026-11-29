package fr.m2.pokequiz.ui.leaderboard

import fr.m2.pokequiz.data.InMemoryScoreRepository
import fr.m2.pokequizz.domain.Score
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
class LeaderboardViewModelTest {
    private val dispatcher = UnconfinedTestDispatcher()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun score(pseudo: String, points: Int) = Score(
        pseudo = pseudo,
        points = points,
        totalTime = 30.seconds,
        hintsUsed = 0,
        playedAtEpochMs = 0,
    )

    @Test
    fun rowsAreRankedAndOnlyTheRequestedScoreIsHighlighted() = runTest(dispatcher) {
        val repo = InMemoryScoreRepository()
        repo.save(score("A", 20))
        val highlighted = repo.save(score("B", 40))
        repo.save(score("C", 30))

        val state = LeaderboardViewModel(repo, highlighted).state.first { !it.isLoading }

        assertEquals(listOf(1, 2, 3), state.rows.map { it.rank })
        assertEquals(listOf("B", "C", "A"), state.rows.map { it.score.pseudo })
        assertEquals(listOf(true, false, false), state.rows.map { it.highlighted })
    }

    @Test
    fun clearEmptiesTheRows() = runTest(dispatcher) {
        val repo = InMemoryScoreRepository()
        repo.save(score("A", 20))
        val vm = LeaderboardViewModel(repo, null)
        backgroundScope.launch { vm.state.collect {} }

        vm.onClear()

        assertEquals(emptyList(), vm.state.value.rows)
    }

    @Test
    fun nothingIsHighlightedWithoutId() = runTest(dispatcher) {
        val repo = InMemoryScoreRepository()
        repo.save(score("A", 20))

        val state = LeaderboardViewModel(repo, null).state.first { !it.isLoading }

        assertEquals(listOf(false), state.rows.map { it.highlighted })
    }
}
