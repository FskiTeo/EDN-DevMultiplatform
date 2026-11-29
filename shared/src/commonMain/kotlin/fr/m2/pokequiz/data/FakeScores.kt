package fr.m2.pokequiz.data
import fr.m2.pokequizz.domain.Score
import kotlin.time.Duration.Companion.seconds
object FakeScores {
    val initial: List<Score> = listOf(
        Score(
            id = 1,
            pseudo = "Sacha",
            points = 50,
            totalTime = 71.seconds,
            hintsUsed = 1,
            playedAtEpochMs = 0L),

        Score(
            id = 2,
            pseudo = "Ondine",
            points = 49,
            totalTime = 64.seconds,
            hintsUsed = 1,
            playedAtEpochMs = 0L),

        Score(
            id = 3,
            pseudo = "Pierre",
            points = 49,
            totalTime = 82.seconds,
            hintsUsed = 1,
            playedAtEpochMs = 0L),

        Score(
            id = 4,
            pseudo = "Hugo",
            points = 33,
            totalTime = 95.seconds,
            hintsUsed = 0,
            playedAtEpochMs = 0L),

        Score(
            id = 5,
            pseudo = "Flora",
            points = 21,
            totalTime = 120.seconds,
            hintsUsed = 1,
            playedAtEpochMs = 0L),
    )
}