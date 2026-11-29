package fr.m2.pokequiz.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ScoreDao {
    @Insert
    suspend fun insert(entity: ScoreEntity): Long

    @Query("SELECT * FROM scores ORDER BY points DESC, totalTimeMs ASC, id ASC LIMIT :limit")
    fun leaderboard(limit: Int): Flow<List<ScoreEntity>>

    @Query("SELECT COUNT(*) FROM scores")
    suspend fun count(): Int

    @Query("DELETE FROM scores")
    suspend fun clear()
}
