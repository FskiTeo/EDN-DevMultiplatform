package fr.m2.pokequizz

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.ui.unit.dp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import fr.m2.pokequiz.data.FakePokemonRepository
import fr.m2.pokequiz.data.FakeScores
import fr.m2.pokequiz.resources.Res
import fr.m2.pokequiz.resources.app_name
import fr.m2.pokequiz.resources.back
import fr.m2.pokequiz.resources.detail_title
import fr.m2.pokequiz.resources.leaderboard_title
import fr.m2.pokequiz.resources.pokedex_title
import fr.m2.pokequiz.resources.pseudo_error_blank
import fr.m2.pokequiz.resources.pseudo_error_length
import fr.m2.pokequiz.resources.quiz_title
import fr.m2.pokequiz.ui.HomeScreen
import fr.m2.pokequiz.ui.leaderboard.LeaderboardRow
import fr.m2.pokequiz.ui.leaderboard.LeaderboardScreen
import fr.m2.pokequiz.ui.pokedex.PokedexScreen
import fr.m2.pokequiz.ui.pokedex.PokemonDetailScreen
import fr.m2.pokequiz.ui.quiz.EnterPseudoContent
import fr.m2.pokequiz.ui.quiz.QuestionContent
import fr.m2.pokequiz.ui.quiz.RevealContent
import fr.m2.pokequiz.ui.theme.PokeQuizTheme
import fr.m2.pokequizz.domain.AnswerChecker
import fr.m2.pokequizz.domain.Pokemon
import fr.m2.pokequizz.domain.PokemonRepository
import fr.m2.pokequizz.domain.PokemonSummary
import fr.m2.pokequizz.domain.QuestionResult
import fr.m2.pokequizz.domain.QuizEngine
import fr.m2.pokequizz.domain.Score
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Duration

sealed interface Screen {
    data object Home : Screen
    data object Pokedex : Screen
    data class Detail(val id: Int) : Screen
    data object Quiz : Screen
    data class Leaderboard(val highlightId: Long? = null) : Screen
}

private val Screen.title: StringResource
    get() = when (this) {
        Screen.Home -> Res.string.app_name
        Screen.Pokedex -> Res.string.pokedex_title
        is Screen.Detail -> Res.string.detail_title
        Screen.Quiz -> Res.string.quiz_title
        is Screen.Leaderboard -> Res.string.leaderboard_title
    }

private val Screen.parent: Screen?
    get() = when (this) {
        Screen.Home -> null
        is Screen.Detail -> Screen.Pokedex
        else -> Screen.Home
    }

private val ScoreOrder = compareByDescending<Score> { it.points }.thenBy { it.totalTime }

private const val LEADERBOARD_SIZE = 20
private const val MAX_PSEUDO_LENGTH = 12

@OptIn(ExperimentalMaterial3Api::class)
@Composable
@Preview
fun App() {
    PokeQuizTheme {
        val repository = remember { FakePokemonRepository() }
        var screen by remember { mutableStateOf<Screen>(Screen.Home) }
        var silhouette by remember { mutableStateOf(false) }
        val scores = remember { mutableStateListOf<Score>().apply { addAll(FakeScores.initial) } }
        val ranking by remember {
            derivedStateOf { scores.sortedWith(ScoreOrder).take(LEADERBOARD_SIZE) }
        }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(stringResource(screen.title)) },
                    navigationIcon = {
                        val parent = screen.parent
                        if (parent != null) {
                            Text(
                                text = "←",
                                modifier = Modifier.size(20.dp).clickable { screen = parent },
                            )
                        }
                    },
                )
            },
        ) { innerPadding ->
            Box(Modifier.fillMaxSize().padding(innerPadding)) {
                when (val current = screen) {
                    Screen.Home -> HomeScreen(
                        onPokedex = { screen = Screen.Pokedex },
                        onQuiz = { screen = Screen.Quiz },
                        onLeaderboard = { screen = Screen.Leaderboard() },
                        silhouette = silhouette,
                        onSilhouetteChange = { silhouette = it },
                    )
                    Screen.Pokedex -> PokedexRoute(
                        repository = repository,
                        onClick = { id -> screen = Screen.Detail(id) },
                    )
                    is Screen.Detail -> DetailRoute(
                        repository = repository,
                        id = current.id,
                        onBack = { screen = Screen.Pokedex },
                    )
                    Screen.Quiz -> QuizRoute(
                        repository = repository,
                        silhouette = silhouette,
                        onSaved = { score ->
                            val saved = score.copy(id = (scores.maxOfOrNull { it.id } ?: 0L) + 1)
                            scores += saved
                            screen = Screen.Leaderboard(highlightId = saved.id)
                        },
                    )
                    is Screen.Leaderboard -> LeaderboardScreen(
                        rows = ranking.mapIndexed { index, score ->
                            LeaderboardRow(index + 1, score, score.id == current.highlightId)
                        },
                        onBack = { screen = Screen.Home },
                    )
                }
            }
        }
    }
}

@Composable
private fun LoadingBox() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
private fun PokedexRoute(repository: PokemonRepository, onClick: (Int) -> Unit) {
    var items by remember { mutableStateOf<List<PokemonSummary>?>(null) }
    LaunchedEffect(Unit) { items = repository.page(offset = 0, limit = 50) }
    val loaded = items
    if (loaded == null) LoadingBox() else PokedexScreen(items = loaded, onClick = onClick)
}

@Composable
private fun DetailRoute(repository: PokemonRepository, id: Int, onBack: () -> Unit) {
    var pokemon by remember(id) { mutableStateOf<Pokemon?>(null) }
    LaunchedEffect(id) { pokemon = repository.pokemon(id) }
    val loaded = pokemon
    if (loaded == null) LoadingBox() else PokemonDetailScreen(pokemon = loaded, onBack = onBack)
}

private sealed interface QuizPhase {
    data object Question : QuizPhase
    data class Reveal(val result: QuestionResult) : QuizPhase
    data object EnterPseudo : QuizPhase
}

@Composable
private fun QuizRoute(repository: PokemonRepository, silhouette: Boolean, onSaved: (Score) -> Unit) {
    var engine by remember { mutableStateOf<QuizEngine?>(null) }
    var phase by remember { mutableStateOf<QuizPhase>(QuizPhase.Question) }
    var input by remember { mutableStateOf("") }
    var hintUsed by remember { mutableStateOf(false) }
    var pseudo by remember { mutableStateOf("") }
    var pseudoError by remember { mutableStateOf<String?>(null) }

    val errorBlank = stringResource(Res.string.pseudo_error_blank)
    val errorTooLong = stringResource(Res.string.pseudo_error_length, MAX_PSEUDO_LENGTH)

    LaunchedEffect(Unit) { engine = QuizEngine(repository.randomPokemons()) }

    val quiz = engine
    if (quiz == null) {
        LoadingBox()
        return
    }

    when (val p = phase) {
        QuizPhase.Question -> {
            val pokemon = quiz.current ?: return
            QuestionContent(
                index = quiz.currentIndex,
                total = quiz.total,
                pokemon = pokemon,
                input = input,
                hint = if (hintUsed) AnswerChecker.hint(pokemon.nameFr) else null,
                elapsed = Duration.ZERO,
                totalPoints = quiz.totalPoints,
                onInputChange = { input = it },
                onHint = { hintUsed = true },
                onSubmit = {
                    val result = quiz.submit(answer = input, hintUsed = hintUsed, elapsed = Duration.ZERO)
                    input = ""
                    hintUsed = false
                    phase = QuizPhase.Reveal(result)
                },
                silhouette = silhouette,
            )
        }
        is QuizPhase.Reveal -> RevealContent(
            result = p.result,
            index = quiz.results.size - 1,
            total = quiz.total,
            totalPoints = quiz.totalPoints,
            isLast = quiz.isFinished,
            onNext = { phase = if (quiz.isFinished) QuizPhase.EnterPseudo else QuizPhase.Question },
        )
        QuizPhase.EnterPseudo -> EnterPseudoContent(
            totalPoints = quiz.totalPoints,
            totalTime = quiz.totalTime,
            pseudo = pseudo,
            error = pseudoError,
            onPseudoChange = {
                pseudo = it
                pseudoError = null
            },
            onSave = {
                val trimmed = pseudo.trim()
                val error = when {
                    trimmed.isEmpty() -> errorBlank
                    trimmed.length > MAX_PSEUDO_LENGTH -> errorTooLong
                    else -> null
                }
                pseudoError = error
                if (error == null) {
                    onSaved(
                        Score(
                            pseudo = trimmed,
                            points = quiz.totalPoints,
                            totalTime = quiz.totalTime,
                            hintsUsed = quiz.results.count { it.hintUsed },
                            playedAtEpochMs = 0L,
                        )
                    )
                }
            },
        )
    }
}
