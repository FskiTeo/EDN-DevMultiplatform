package fr.m2.pokequiz.data.local

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DataStoreUserPrefsRepositoryTest {
    private val dir = Files.createTempDirectory("prefs").toFile()
    private val repo = DataStoreUserPrefsRepository(
        createDataStore { dir.resolve(DATA_STORE_FILE_NAME).absolutePath },
    )

    @Test
    fun lastPseudoIsNullInitiallyThenStored() = runBlocking {
        assertNull(repo.lastPseudo.first())

        repo.setLastPseudo("Sacha")

        assertEquals("Sacha", repo.lastPseudo.first())
    }
}
