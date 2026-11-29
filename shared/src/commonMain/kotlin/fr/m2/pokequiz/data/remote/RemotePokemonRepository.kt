package fr.m2.pokequiz.data.remote

import fr.m2.pokequizz.domain.Pokemon
import fr.m2.pokequizz.domain.PokemonRepository
import fr.m2.pokequizz.domain.PokemonSummary
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class RemotePokemonRepository(private val api: PokeApiClient) : PokemonRepository {

    private val mutex = Mutex()
    private var cachedPokedex: List<PokemonDto>? = null
    private val cache = mutableMapOf<Int, Pokemon>()

    private suspend fun pokedex(): List<PokemonDto> {
        mutex.withLock { cachedPokedex }?.let { return it }
        val result = api.pokedex().filter { it.id > 0 }
        mutex.withLock { cachedPokedex = result }
        return result
    }

    override suspend fun speciesCount(): Int = pokedex().size

    override suspend fun pokemon(id: Int): Pokemon {
        require(id > 0) { "Identifiant invalide : $id" }
        mutex.withLock { cache[id] }?.let { return it }
        val pokemon = api.pokemon(id).toDomain()
        mutex.withLock { cache[id] = pokemon }
        return pokemon
    }

    override suspend fun page(offset: Int, limit: Int): List<PokemonSummary> =
        pokedex().drop(offset).take(limit).map { it.toSummary() }

    override suspend fun randomPokemons(count: Int): List<Pokemon> {
        val ids = pokedex().map { it.id }.shuffled().take(count)
        return coroutineScope {
            ids.map { id -> async { pokemon(id) } }.awaitAll()
        }
    }
}
