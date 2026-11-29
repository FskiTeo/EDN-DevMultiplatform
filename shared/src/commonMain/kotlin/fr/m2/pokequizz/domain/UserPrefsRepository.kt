package fr.m2.pokequizz.domain

import kotlinx.coroutines.flow.Flow

interface UserPrefsRepository {
    val lastPseudo: Flow<String?>
    suspend fun setLastPseudo(pseudo: String)
}
