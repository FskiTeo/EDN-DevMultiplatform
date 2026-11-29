package fr.m2.pokequiz.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import fr.m2.pokequizz.domain.QUESTIONS_PER_GAME
import fr.m2.pokequizz.domain.UserPrefsRepository
import fr.m2.pokequizz.domain.UserPrefsRepository.Companion.QUESTION_COUNT_OPTIONS
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import okio.IOException

class DataStoreUserPrefsRepository(
    private val dataStore: DataStore<Preferences>,
) : UserPrefsRepository {

    private val safeData: Flow<Preferences> = dataStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }

    override val lastPseudo: Flow<String?> = safeData.map { prefs -> prefs[LAST_PSEUDO] }

    override val questionCount: Flow<Int> = safeData.map { prefs ->
        prefs[QUESTION_COUNT]?.takeIf { it in QUESTION_COUNT_OPTIONS } ?: QUESTIONS_PER_GAME
    }

    override suspend fun setLastPseudo(pseudo: String) {
        dataStore.edit { prefs -> prefs[LAST_PSEUDO] = pseudo }
    }

    override suspend fun setQuestionCount(count: Int) {
        require(count in QUESTION_COUNT_OPTIONS) { "Nombre de questions non autorisé : $count" }
        dataStore.edit { prefs -> prefs[QUESTION_COUNT] = count }
    }

    private companion object {
        val LAST_PSEUDO = stringPreferencesKey("last_pseudo")
        val QUESTION_COUNT = intPreferencesKey("question_count")
    }
}
