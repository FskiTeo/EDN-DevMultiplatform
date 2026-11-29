package fr.m2.pokequiz.data

import fr.m2.pokequizz.domain.QUESTIONS_PER_GAME
import fr.m2.pokequizz.domain.UserPrefsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class InMemoryUserPrefsRepository(
    initialPseudo: String? = null,
    initialQuestionCount: Int = QUESTIONS_PER_GAME,
) : UserPrefsRepository {
    private val pseudo = MutableStateFlow(initialPseudo)
    private val count = MutableStateFlow(initialQuestionCount)

    override val lastPseudo: Flow<String?> = pseudo
    override val questionCount: Flow<Int> = count

    override suspend fun setLastPseudo(pseudo: String) {
        this.pseudo.value = pseudo
    }

    override suspend fun setQuestionCount(count: Int) {
        require(count in UserPrefsRepository.QUESTION_COUNT_OPTIONS)
        this.count.value = count
    }
}
