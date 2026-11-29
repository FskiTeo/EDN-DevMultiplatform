package fr.m2.pokequiz.data.local

import fr.m2.pokequizz.domain.QUESTIONS_PER_GAME
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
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

    @Test
    fun questionCountDefaultsAndOnlyAcceptsAllowedValues() = runBlocking {
        assertEquals(QUESTIONS_PER_GAME, repo.questionCount.first())

        repo.setQuestionCount(10)
        assertEquals(10, repo.questionCount.first())

        assertFailsWith<IllegalArgumentException> { repo.setQuestionCount(100_000) }
        assertEquals(10, repo.questionCount.first())
    }
}
