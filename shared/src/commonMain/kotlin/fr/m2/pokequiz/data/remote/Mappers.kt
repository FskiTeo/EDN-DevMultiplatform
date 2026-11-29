package fr.m2.pokequiz.data.remote

import fr.m2.pokequiz.data.artworkUrl
import fr.m2.pokequizz.domain.Pokemon
import fr.m2.pokequizz.domain.PokemonSummary

private const val MAX_NAME_LENGTH = 64

fun PokemonDto.toDomain(): Pokemon = Pokemon(
    id = id,
    nameFr = name.fr.trim().take(MAX_NAME_LENGTH),
    nameEn = name.en.trim().take(MAX_NAME_LENGTH),
    imageUrl = artworkUrl(id),
    types = types.orEmpty().map { it.name.toDomainType() },
)

fun PokemonDto.toSummary(): PokemonSummary = PokemonSummary(
    id = id,
    name = name.en.trim().take(MAX_NAME_LENGTH),
    imageUrl = artworkUrl(id),
)

private fun String.toDomainType(): String = when (val type = trim().lowercase()) {
    "feu" -> "fire"
    "eau" -> "water"
    "électrik" -> "electric"
    "plante" -> "grass"
    "glace" -> "ice"
    "combat" -> "fighting"
    "sol" -> "ground"
    "vol" -> "flying"
    "psy" -> "psychic"
    "insecte" -> "bug"
    "roche" -> "rock"
    "spectre" -> "ghost"
    "ténèbres" -> "dark"
    "acier" -> "steel"
    "fée" -> "fairy"
    else -> type
}
