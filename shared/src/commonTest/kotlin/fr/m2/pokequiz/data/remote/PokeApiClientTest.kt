package fr.m2.pokequiz.data.remote

import fr.m2.pokequizz.domain.DataException
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class PokeApiClientTest {
    private val jsonHeaders = headersOf(HttpHeaders.ContentType, "application/json")

    private fun entry(id: Int) =
        """{"pokedex_id":$id,"name":{"fr":"Test$id","en":"Test$id"},"sprites":{"regular":"image$id"},"types":[]}"""

    private fun api(engine: MockEngine, maxRetries: Int = 0) =
        PokeApiClient(createHttpClient(engine, enableLogging = false, maxRetries = maxRetries))

    @Test
    fun pokemonCallsTheExpectedUrl() = runTest {
        val engine = MockEngine { respond(entry(25), HttpStatusCode.OK, jsonHeaders) }

        assertEquals(25, api(engine).pokemon(25).id)
        val url = engine.requestHistory.single().url
        assertEquals("tyradex.app", url.host)
        assertEquals("/api/v1/pokemon/25", url.encodedPath)
    }

    @Test
    fun repositoryCachesListAndPaginatesActualIds() = runTest {
        val engine = MockEngine { request ->
            when (request.url.encodedPath) {
                "/api/v1/pokemon" -> respond("[${entry(0)},${entry(1)},${entry(25)}]", HttpStatusCode.OK, jsonHeaders)
                "/api/v1/pokemon/1" -> respond(entry(1), HttpStatusCode.OK, jsonHeaders)
                "/api/v1/pokemon/25" -> respond(entry(25), HttpStatusCode.OK, jsonHeaders)
                else -> respond("Not Found", HttpStatusCode.NotFound)
            }
        }
        val repo = RemotePokemonRepository(api(engine))

        assertEquals(2, repo.speciesCount())
        assertEquals(listOf(25), repo.page(1, 1).map { it.id })
        assertEquals(setOf(1, 25), repo.randomPokemons(2).map { it.id }.toSet())
        repo.pokemon(25)
        assertEquals(1, engine.requestHistory.count { it.url.encodedPath == "/api/v1/pokemon" })
        assertEquals(1, engine.requestHistory.count { it.url.encodedPath == "/api/v1/pokemon/25" })
    }

    @Test
    fun httpNotFoundIsMappedToDomainError() = runTest {
        val engine = MockEngine { respond("Not Found", HttpStatusCode.NotFound) }

        assertFailsWith<DataException.NotFound> { api(engine).pokemon(99999) }
    }

    @Test
    fun tyradexNotFoundInSuccessfulResponseIsMappedToDomainError() = runTest {
        val engine = MockEngine {
            respond("""{"status":404,"message":"Pokémon introuvable"}""", HttpStatusCode.OK, jsonHeaders)
        }

        assertFailsWith<DataException.NotFound> { api(engine).pokemon(99999) }
    }

    @Test
    fun serverErrorIsMappedToDomainError() = runTest {
        val engine = MockEngine { respond("oops", HttpStatusCode.ServiceUnavailable) }

        assertFailsWith<DataException.Server> { api(engine).pokemon(1) }
    }

    @Test
    fun networkFailureIsMappedToDomainError() = runTest {
        val engine = MockEngine { throw IOException("offline") }

        assertFailsWith<DataException.Network> { api(engine).pokedex() }
    }

    @Test
    fun malformedJsonIsMappedToDomainError() = runTest {
        val engine = MockEngine { respond("""[{"pokedex_id":"x"}]""", HttpStatusCode.OK, jsonHeaders) }

        assertFailsWith<DataException.InvalidData> { api(engine).pokedex() }
    }

    @Test
    fun serverErrorsAreRetriedButNotFoundIsNot() = runTest {
        var calls = 0
        val flaky = MockEngine {
            calls++
            if (calls == 1) respond("oops", HttpStatusCode.ServiceUnavailable)
            else respond(entry(7), HttpStatusCode.OK, jsonHeaders)
        }
        assertEquals(7, api(flaky, maxRetries = 1).pokemon(7).id)
        assertEquals(2, flaky.requestHistory.size)

        val missing = MockEngine { respond("Not Found", HttpStatusCode.NotFound) }
        assertFailsWith<DataException.NotFound> { api(missing, maxRetries = 2).pokemon(1) }
        assertEquals(1, missing.requestHistory.size)
    }
}
