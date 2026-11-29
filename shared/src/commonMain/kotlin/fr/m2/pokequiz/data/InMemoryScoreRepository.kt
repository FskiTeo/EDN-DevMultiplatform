package fr.m2.pokequiz.data

import fr.m2.pokequizz.domain.Score
import fr.m2.pokequizz.domain.ScoreRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class InMemoryScoreRepository : ScoreRepository {
    private val scores = MutableStateFlow<List<Score>>(emptyList())
    private val mutex = Mutex()
    private var nextId = 1L

    override fun leaderboard(limit: Int): Flow<List<Score>> =
        scores.map { it.take(limit) }

    override suspend fun save(score: Score): Long = mutex.withLock {
        val id = nextId++
        scores.update { (it + score.copy(id = id)).sortedWith(RANKING) }
        id
    }

    override suspend fun clear() {
        mutex.withLock { scores.value = emptyList() }
    }

    companion object {
        val RANKING: Comparator<Score> =
            compareByDescending<Score> { it.points }.thenBy { it.totalTime }
    }
}
