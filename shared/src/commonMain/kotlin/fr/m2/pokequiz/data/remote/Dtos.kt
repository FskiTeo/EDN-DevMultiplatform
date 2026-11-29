package fr.m2.pokequiz.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PokemonNameDto(val fr: String, val en: String)

@Serializable
data class PokemonSpritesDto(val regular: String)

@Serializable
data class PokemonTypeDto(val name: String)

@Serializable
data class PokemonDto(
    @SerialName("pokedex_id") val id: Int,
    val name: PokemonNameDto,
    val sprites: PokemonSpritesDto,
    val types: List<PokemonTypeDto>? = null,
)
