package fr.m2.pokequiz.data.local

import fr.m2.pokequiz.data.artworkUrl
import fr.m2.pokequizz.domain.Pokemon
import fr.m2.pokequizz.domain.Score
import kotlin.time.Duration.Companion.milliseconds

fun ScoreEntity.toDomain(): Score = Score(
    id = id,
    pseudo = pseudo,
    points = points,
    totalTime = totalTimeMs.milliseconds,
    hintsUsed = hintsUsed,
    playedAtEpochMs = playedAtEpochMs,
    bestStreak = bestStreak,
)

fun Score.toEntity(): ScoreEntity = ScoreEntity(
    id = id,
    pseudo = pseudo,
    points = points,
    totalTimeMs = totalTime.inWholeMilliseconds,
    hintsUsed = hintsUsed,
    playedAtEpochMs = playedAtEpochMs,
    bestStreak = bestStreak,
)

fun CachedPokemonEntity.toDomain(): Pokemon = Pokemon(
    id = id,
    nameFr = nameFr,
    nameEn = nameEn,
    imageUrl = artworkUrl(id),
    types = if (typesCsv.isEmpty()) emptyList() else typesCsv.split(TYPES_SEPARATOR),
)

fun Pokemon.toCacheEntity(nowEpochMs: Long): CachedPokemonEntity = CachedPokemonEntity(
    id = id,
    nameFr = nameFr,
    nameEn = nameEn,
    imageUrl = imageUrl,
    typesCsv = types.joinToString(TYPES_SEPARATOR),
    cachedAtEpochMs = nowEpochMs,
)

private const val TYPES_SEPARATOR = ","
