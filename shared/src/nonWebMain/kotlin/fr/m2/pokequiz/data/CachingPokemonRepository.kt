package fr.m2.pokequiz.data

import fr.m2.pokequiz.data.local.PokemonCacheDao
import fr.m2.pokequiz.data.local.toCacheEntity
import fr.m2.pokequiz.data.local.toDomain
import fr.m2.pokequizz.domain.Pokemon
import fr.m2.pokequizz.domain.PokemonRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalTime::class)
class CachingPokemonRepository(
    private val remote: PokemonRepository,
    private val dao: PokemonCacheDao,
    private val clock: Clock = Clock.System,
    private val ttl: Duration = 30.days,
) : PokemonRepository by remote {

    override suspend fun pokemon(id: Int): Pokemon {
        val now = clock.now().toEpochMilliseconds()
        val cached = dao.byId(id)
        if (cached != null && now - cached.cachedAtEpochMs < ttl.inWholeMilliseconds) {
            return cached.toDomain()
        }
        return try {
            remote.pokemon(id).also { dao.upsert(it.toCacheEntity(now)) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            cached?.toDomain() ?: throw e
        }
    }

    override suspend fun randomPokemons(count: Int): List<Pokemon> =
        try {
            val total = remote.speciesCount()
            val ids = remote.page(0, total).map { it.id }.shuffled().take(count)
            coroutineScope {
                ids.map { id -> async { pokemon(id) } }.awaitAll()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val cached = dao.random(count)
            if (cached.size < count) throw e
            cached.map { it.toDomain() }
        }
}
