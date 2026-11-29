package fr.m2.pokequiz.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import fr.m2.pokequizz.domain.UserPrefsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import okio.IOException

class DataStoreUserPrefsRepository(
    private val dataStore: DataStore<Preferences>,
) : UserPrefsRepository {

    override val lastPseudo: Flow<String?> = dataStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { prefs -> prefs[LAST_PSEUDO] }

    override suspend fun setLastPseudo(pseudo: String) {
        dataStore.edit { prefs -> prefs[LAST_PSEUDO] = pseudo }
    }

    private companion object {
        val LAST_PSEUDO = stringPreferencesKey("last_pseudo")
    }
}
