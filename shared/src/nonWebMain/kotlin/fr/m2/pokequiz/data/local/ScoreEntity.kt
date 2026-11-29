package fr.m2.pokequiz.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "scores",
    indices = [Index(value = ["points", "totalTimeMs"])],
)
data class ScoreEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val pseudo: String,
    val points: Int,
    val totalTimeMs: Long,
    val hintsUsed: Int,
    val playedAtEpochMs: Long,
    @ColumnInfo(defaultValue = "0") val bestStreak: Int = 0,
)
