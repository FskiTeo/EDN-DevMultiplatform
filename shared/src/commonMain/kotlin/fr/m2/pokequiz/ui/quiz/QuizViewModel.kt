package fr.m2.pokequiz.ui.quiz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.m2.pokequiz.ui.toUiError
import fr.m2.pokequizz.domain.AnswerChecker
import fr.m2.pokequizz.domain.PokemonRepository
import fr.m2.pokequizz.domain.QUESTIONS_PER_GAME
import fr.m2.pokequizz.domain.QuestionResult
import fr.m2.pokequizz.domain.QuizEngine
import fr.m2.pokequizz.domain.Score
import fr.m2.pokequizz.domain.ScoreRepository
import fr.m2.pokequizz.domain.UserPrefsRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.ExperimentalTime
import kotlin.time.TimeMark
import kotlin.time.TimeSource

class QuizViewModel(
    private val repo: PokemonRepository,
    private val scores: ScoreRepository,
    private val prefs: UserPrefsRepository,
    private val timeSource: TimeSource = TimeSource.Monotonic,
) : ViewModel() {

    val state: StateFlow<QuizUiState>
        field = MutableStateFlow<QuizUiState>(QuizUiState.Loading)

    val imageUrls: StateFlow<List<String>>
        field = MutableStateFlow<List<String>>(emptyList())

    private var engine: QuizEngine? = null
    private var hintUsed = false
    private var questionMark: TimeMark? = null
    private var chronoJob: Job? = null
    private var saving = false
    private var lastPseudo = ""

    init {
        viewModelScope.launch { lastPseudo = readLastPseudo() }
        restart()
    }

    fun restart() {
        chronoJob?.cancel()
        saving = false
        state.value = QuizUiState.Loading
        viewModelScope.launch {
            try {
                val pokemons = repo.randomPokemons(readQuestionCount())
                imageUrls.value = pokemons.map { it.imageUrl }
                engine = QuizEngine(pokemons)
                startQuestion()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                state.value = QuizUiState.Error(e.toUiError())
            }
        }
    }

    private fun startQuestion() {
        val e = engine ?: return
        val pokemon = e.current ?: return
        hintUsed = false
        val mark = timeSource.markNow()
        questionMark = mark
        state.value = QuizUiState.Question(
            index = e.currentIndex,
            total = e.total,
            pokemon = pokemon,
            input = "",
            hint = null,
            elapsed = Duration.ZERO,
            totalPoints = e.totalPoints,
        )
        chronoJob?.cancel()
        chronoJob = viewModelScope.launch {
            while (isActive) {
                state.update { s ->
                    if (s is QuizUiState.Question) s.copy(elapsed = mark.elapsedNow()) else s
                }
                delay(TICK_MS)
            }
        }
    }

    fun onInputChange(text: String) {
        state.update { s -> if (s is QuizUiState.Question) s.copy(input = text) else s }
    }

    fun onHint() {
        val s = state.value as? QuizUiState.Question ?: return
        if (s.hint != null) return
        hintUsed = true
        state.value = s.copy(hint = AnswerChecker.hint(s.pokemon.nameFr))
    }

    fun onSubmit() {
        val s = state.value as? QuizUiState.Question ?: return
        val e = engine ?: return
        val elapsed = questionMark?.elapsedNow() ?: return
        chronoJob?.cancel()
        val result = e.submit(answer = s.input, hintUsed = hintUsed, elapsed = elapsed)
        state.value = QuizUiState.Reveal(
            index = s.index,
            total = s.total,
            result = result,
            totalPoints = e.totalPoints,
            isLast = e.isFinished,
        )
    }

    fun onNext() {
        val s = state.value as? QuizUiState.Reveal ?: return
        val e = engine ?: return
        if (s.isLast) {
            state.value = QuizUiState.EnterPseudo(
                totalPoints = e.totalPoints,
                totalTime = e.totalTime,
                pseudo = lastPseudo,
                error = null,
            )
        } else {
            startQuestion()
        }
    }

    fun onPseudoChange(text: String) {
        state.update { s ->
            if (s is QuizUiState.EnterPseudo) s.copy(pseudo = text, error = null) else s
        }
    }

    @OptIn(ExperimentalTime::class)
    fun onSavePseudo() {
        val s = state.value as? QuizUiState.EnterPseudo ?: return
        val e = engine ?: return
        if (saving) return
        val pseudo = s.pseudo.trim()
        val error = when {
            pseudo.isEmpty() -> PseudoError.Blank
            pseudo.length > MAX_PSEUDO_LENGTH -> PseudoError.TooLong
            else -> null
        }
        if (error != null) {
            state.value = s.copy(error = error)
            return
        }
        saving = true
        viewModelScope.launch {
            try {
                val id = scores.save(
                    Score(
                        pseudo = pseudo,
                        points = e.totalPoints,
                        totalTime = e.totalTime,
                        hintsUsed = e.results.count { it.hintUsed },
                        playedAtEpochMs = Clock.System.now().toEpochMilliseconds(),
                        bestStreak = e.results.bestStreak(),
                    )
                )
                rememberPseudo(pseudo)
                state.value = QuizUiState.Saved(id)
            } catch (ex: CancellationException) {
                throw ex
            } catch (ex: Exception) {
                saving = false
                state.value = s.copy(error = PseudoError.SaveFailed)
            }
        }
    }

    private suspend fun readQuestionCount(): Int =
        try {
            prefs.questionCount.first()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            QUESTIONS_PER_GAME
        }

    private suspend fun readLastPseudo(): String =
        try {
            prefs.lastPseudo.first().orEmpty()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            ""
        }

    private suspend fun rememberPseudo(pseudo: String) {
        lastPseudo = pseudo
        try {
            prefs.setLastPseudo(pseudo)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return
        }
    }

    private fun List<QuestionResult>.bestStreak(): Int {
        var best = 0
        var current = 0
        for (result in this) {
            current = if (result.correct) current + 1 else 0
            best = maxOf(best, current)
        }
        return best
    }

    companion object {
        const val MAX_PSEUDO_LENGTH = 16
        private const val TICK_MS = 100L
    }
}
