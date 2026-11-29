package fr.m2.pokequiz.data

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import fr.m2.pokequiz.data.local.PokeQuizDatabase
import fr.m2.pokequizz.domain.DataException
import fr.m2.pokequizz.domain.Pokemon
import fr.m2.pokequizz.domain.PokemonRepository
import fr.m2.pokequizz.domain.PokemonSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.io.IOException
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@OptIn(ExperimentalTime::class)
class CachingPokemonRepositoryTest {
    private class FakeRemote : PokemonRepository {
        var calls = 0
        var offline = false
        override suspend fun speciesCount() = FakePokemons.all.size
        override suspend fun page(offset: Int, limit: Int) =
            FakePokemons.all.drop(offset).take(limit).map { PokemonSummary(it.id, it.nameEn, it.imageUrl) }
        override suspend fun randomPokemons(count: Int): List<Pokemon> = error("unused")
        override suspend fun pokemon(id: Int): Pokemon {
            calls++
            if (offline) throw DataException.Network(IOException("offline"))
            return FakePokemons.all.first { it.id == id }
        }
    }

    private class FakeClock(var now: Instant) : Clock {
        override fun now() = now
    }

    private val db = Room.inMemoryDatabaseBuilder<PokeQuizDatabase>()
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()
    private val remote = FakeRemote()
    private val clock = FakeClock(Instant.fromEpochMilliseconds(1_000_000))
    private val repo = CachingPokemonRepository(remote, db.pokemonCacheDao(), clock)

    @AfterTest
    fun tearDown() = db.close()

    @Test
    fun secondReadComesFromCache() = runBlocking {
        assertEquals(FakePokemons.pikachu, repo.pokemon(25))
        assertEquals(FakePokemons.pikachu, repo.pokemon(25))

        assertEquals(1, remote.calls)
        assertEquals(1, db.pokemonCacheDao().count())
    }

    @Test
    fun expiredEntryIsRefreshed() = runBlocking {
        repo.pokemon(1)
        clock.now = clock.now.plus(31.days)

        repo.pokemon(1)

        assertEquals(2, remote.calls)
    }

    @Test
    fun staleEntryIsReturnedWhenOffline() = runBlocking {
        repo.pokemon(39)
        clock.now = clock.now.plus(31.days)
        remote.offline = true

        assertEquals(listOf("normal", "fairy"), repo.pokemon(39).types)
    }

    @Test
    fun missingEntryOfflineRethrowsTheNetworkError() = runBlocking {
        remote.offline = true

        assertFailsWith<DataException.Network> { repo.pokemon(4) }
        Unit
    }

    @Test
    fun randomPokemonsFallBackToTheCacheWhenOffline() = runBlocking {
        repo.randomPokemons(5)
        remote.offline = true
        clock.now = clock.now.plus(31.days)

        val offline = CachingPokemonRepository(
            object : PokemonRepository by remote {
                override suspend fun speciesCount(): Int = throw DataException.Network(IOException("offline"))
            },
            db.pokemonCacheDao(),
            clock,
        )

        assertEquals(5, offline.randomPokemons(5).map { it.id }.toSet().size)
        assertFailsWith<DataException.Network> { offline.randomPokemons(6) }
        Unit
    }

    @Test
    fun randomPokemonsGoThroughTheCache() = runBlocking {
        val picked = repo.randomPokemons(5)

        assertEquals(5, picked.map { it.id }.toSet().size)
        assertEquals(5, db.pokemonCacheDao().count())
    }
}
