package fr.m2.pokequiz.ui.quiz

import fr.m2.pokequiz.ui.UiError
import fr.m2.pokequizz.domain.Pokemon
import fr.m2.pokequizz.domain.QuestionResult
import kotlin.time.Duration

enum class PseudoError { Blank, TooLong, SaveFailed }

sealed interface QuizUiState {
    data object Loading : QuizUiState

    data class Question(
        val index: Int,
        val total: Int,
        val pokemon: Pokemon,
        val input: String,
        val hint: String?,
        val elapsed: Duration,
        val totalPoints: Int,
    ) : QuizUiState

    data class Reveal(
        val index: Int,
        val total: Int,
        val result: QuestionResult,
        val totalPoints: Int,
        val isLast: Boolean,
    ) : QuizUiState

    data class EnterPseudo(
        val totalPoints: Int,
        val totalTime: Duration,
        val pseudo: String,
        val error: PseudoError?,
    ) : QuizUiState

    data class Saved(val scoreId: Long) : QuizUiState

    data class Error(val error: UiError) : QuizUiState
}
