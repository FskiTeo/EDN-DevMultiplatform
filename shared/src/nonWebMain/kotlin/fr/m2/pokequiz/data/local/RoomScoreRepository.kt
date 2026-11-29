package fr.m2.pokequiz.data.local

import fr.m2.pokequizz.domain.Score
import fr.m2.pokequizz.domain.ScoreRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomScoreRepository(private val dao: ScoreDao) : ScoreRepository {
    override fun leaderboard(limit: Int): Flow<List<Score>> =
        dao.leaderboard(limit).map { entities -> entities.map { it.toDomain() } }

    override suspend fun save(score: Score): Long =
        dao.insert(score.toEntity())

    override suspend fun clear() {
        dao.clear()
    }
}
