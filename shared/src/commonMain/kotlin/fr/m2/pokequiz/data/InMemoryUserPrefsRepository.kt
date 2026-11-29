package fr.m2.pokequiz.data

import fr.m2.pokequizz.domain.UserPrefsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class InMemoryUserPrefsRepository(initialPseudo: String? = null) : UserPrefsRepository {
    private val pseudo = MutableStateFlow(initialPseudo)

    override val lastPseudo: Flow<String?> = pseudo

    override suspend fun setLastPseudo(pseudo: String) {
        this.pseudo.value = pseudo
    }
}
