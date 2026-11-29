package fr.m2.pokequizz.domain

import kotlinx.coroutines.flow.Flow

interface UserPrefsRepository {
    val lastPseudo: Flow<String?>
    suspend fun setLastPseudo(pseudo: String)

    val questionCount: Flow<Int>
    suspend fun setQuestionCount(count: Int)

    companion object {
        val QUESTION_COUNT_OPTIONS: List<Int> = listOf(QUESTIONS_PER_GAME, 10)
    }
}
