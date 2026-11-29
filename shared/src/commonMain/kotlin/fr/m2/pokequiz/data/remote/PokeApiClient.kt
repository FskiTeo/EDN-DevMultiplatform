package fr.m2.pokequiz.data.remote

import fr.m2.pokequizz.domain.DataException
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonPrimitive

class PokeApiClient(private val http: HttpClient) {

    suspend fun pokedex(): List<PokemonDto> = apiCall {
        http.get("pokemon").body()
    }

    suspend fun pokemon(id: Int): PokemonDto = apiCall {
        val response = http.get("pokemon/$id").body<JsonObject>()
        val status = response["status"]?.jsonPrimitive?.intOrNull
        if (status != null) {
            val cause = IllegalStateException("Tyradex status $status")
            throw if (status == 404) DataException.NotFound(cause) else DataException.Server(cause)
        }
        PokeApiJson.decodeFromJsonElement(PokemonDto.serializer(), response)
    }
}
