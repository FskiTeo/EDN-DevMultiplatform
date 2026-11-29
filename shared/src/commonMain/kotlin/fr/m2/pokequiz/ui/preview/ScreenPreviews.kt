package fr.m2.pokequiz.ui.preview

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.tooling.preview.Preview
import coil3.ColorImage
import coil3.annotation.ExperimentalCoilApi
import coil3.compose.AsyncImagePreviewHandler
import coil3.compose.LocalAsyncImagePreviewHandler
import fr.m2.pokequiz.data.FakePokemons
import fr.m2.pokequiz.data.FakeScores
import fr.m2.pokequiz.ui.HomeScreen
import fr.m2.pokequiz.ui.leaderboard.LeaderboardRow
import fr.m2.pokequiz.ui.leaderboard.LeaderboardScreen
import fr.m2.pokequiz.ui.pokedex.PokedexScreen
import fr.m2.pokequiz.ui.pokedex.PokemonDetailScreen
import fr.m2.pokequiz.ui.quiz.EnterPseudoContent
import fr.m2.pokequiz.ui.quiz.QuestionContent
import fr.m2.pokequiz.ui.quiz.RevealContent
import fr.m2.pokequiz.ui.theme.PokeQuizTheme
import fr.m2.pokequizz.domain.PokemonSummary
import fr.m2.pokequizz.domain.QuestionResult
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoilApi::class)
@Composable
private fun PreviewFrame(darkTheme: Boolean, content: @Composable () -> Unit) {
    val handler = AsyncImagePreviewHandler { ColorImage(Color(0xFFF7D02C).toArgb()) }
    CompositionLocalProvider(LocalAsyncImagePreviewHandler provides handler) {
        PokeQuizTheme(darkTheme = darkTheme) {
            Surface { content() }
        }
    }
}

private val previewSummaries = FakePokemons.all.map { PokemonSummary(it.id, it.nameEn, it.imageUrl) }

private val previewWrongResult = QuestionResult(
    pokemon = FakePokemons.pikachu,
    answer = "Raichu",
    correct = false,
    hintUsed = true,
    elapsed = 12.seconds,
    points = 0,
)

private val previewCorrectResult = previewWrongResult.copy(
    answer = "pikachu",
    correct = true,
    hintUsed = false,
    elapsed = 4.seconds,
    points = 11,
)

@Composable
private fun HomePreview(darkTheme: Boolean) = PreviewFrame(darkTheme) {
    HomeScreen(onPokedex = {}, onQuiz = {}, onLeaderboard = {})
}

@Preview
@Composable
private fun HomeLightPreview() = HomePreview(darkTheme = false)

@Preview
@Composable
private fun HomeDarkPreview() = HomePreview(darkTheme = true)

@Composable
private fun PokedexPreview(darkTheme: Boolean) = PreviewFrame(darkTheme) {
    PokedexScreen(
        items = previewSummaries,
        isLoadingMore = true,
        error = null,
        endReached = false,
        onLoadMore = {},
        onClick = {},
    )
}

@Preview
@Composable
private fun PokedexLightPreview() = PokedexPreview(darkTheme = false)

@Preview
@Composable
private fun PokedexDarkPreview() = PokedexPreview(darkTheme = true)

@Composable
private fun DetailPreview(darkTheme: Boolean) = PreviewFrame(darkTheme) {
    PokemonDetailScreen(pokemon = FakePokemons.all.first { it.id == 39 }, onBack = {})
}

@Preview
@Composable
private fun DetailLightPreview() = DetailPreview(darkTheme = false)

@Preview
@Composable
private fun DetailDarkPreview() = DetailPreview(darkTheme = true)

@Composable
private fun QuestionPreview(darkTheme: Boolean, input: String, hint: String?) = PreviewFrame(darkTheme) {
    QuestionContent(
        index = 1,
        total = 5,
        pokemon = FakePokemons.pikachu,
        input = input,
        hint = hint,
        elapsed = 7.seconds,
        totalPoints = 11,
        onInputChange = {},
        onHint = {},
        onSubmit = {},
    )
}

@Preview
@Composable
private fun QuestionLightPreview() = QuestionPreview(darkTheme = false, input = "Pika", hint = "P")

@Preview
@Composable
private fun QuestionDarkPreview() = QuestionPreview(darkTheme = true, input = "", hint = null)

@Composable
private fun RevealPreview(darkTheme: Boolean, result: QuestionResult, isLast: Boolean) = PreviewFrame(darkTheme) {
    RevealContent(
        result = result,
        index = 1,
        total = 5,
        totalPoints = 11 + result.points,
        isLast = isLast,
        onNext = {},
    )
}

@Preview
@Composable
private fun RevealLightPreview() = RevealPreview(darkTheme = false, result = previewCorrectResult, isLast = false)

@Preview
@Composable
private fun RevealDarkPreview() = RevealPreview(darkTheme = true, result = previewWrongResult, isLast = true)

@Composable
private fun EnterPseudoPreview(darkTheme: Boolean, pseudo: String, error: String?) = PreviewFrame(darkTheme) {
    EnterPseudoContent(
        totalPoints = 38,
        totalTime = 74.seconds,
        pseudo = pseudo,
        error = error,
        onPseudoChange = {},
        onSave = {},
    )
}

@Preview
@Composable
private fun EnterPseudoLightPreview() = EnterPseudoPreview(darkTheme = false, pseudo = "Sacha", error = null)

@Preview
@Composable
private fun EnterPseudoDarkPreview() =
    EnterPseudoPreview(darkTheme = true, pseudo = "DresseurDeKantoXY", error = "16 caractères maximum")

@Composable
private fun LeaderboardPreview(darkTheme: Boolean, highlightId: Long?) = PreviewFrame(darkTheme) {
    LeaderboardScreen(
        rows = FakeScores.initial.mapIndexed { index, score ->
            LeaderboardRow(rank = index + 1, score = score, highlighted = score.id == highlightId)
        },
        onBack = {},
    )
}

@Preview
@Composable
private fun LeaderboardLightPreview() = LeaderboardPreview(darkTheme = false, highlightId = 2L)

@Preview
@Composable
private fun LeaderboardDarkPreview() = LeaderboardPreview(darkTheme = true, highlightId = null)

@Preview
@Composable
private fun LeaderboardEmptyPreview() = PreviewFrame(darkTheme = false) {
    LeaderboardScreen(rows = emptyList(), onBack = {})
}
