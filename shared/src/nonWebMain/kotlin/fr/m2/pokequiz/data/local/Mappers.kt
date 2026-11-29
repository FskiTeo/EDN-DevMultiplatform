package fr.m2.pokequiz.data.local

import fr.m2.pokequizz.domain.Score
import kotlin.time.Duration.Companion.milliseconds

fun ScoreEntity.toDomain(): Score = Score(
    id = id,
    pseudo = pseudo,
    points = points,
    totalTime = totalTimeMs.milliseconds,
    hintsUsed = hintsUsed,
    playedAtEpochMs = playedAtEpochMs,
)

fun Score.toEntity(): ScoreEntity = ScoreEntity(
    id = id,
    pseudo = pseudo,
    points = points,
    totalTimeMs = totalTime.inWholeMilliseconds,
    hintsUsed = hintsUsed,
    playedAtEpochMs = playedAtEpochMs,
)
