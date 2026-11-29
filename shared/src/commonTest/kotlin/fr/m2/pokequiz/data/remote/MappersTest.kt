package fr.m2.pokequiz.data.remote

import kotlin.test.Test
import kotlin.test.assertEquals

class MappersTest {
    @Test
    fun tyradexPokemonMapsNamesImageAndTypes() {
        val dto = PokeApiJson.decodeFromString<PokemonDto>(
            """{"pokedex_id":1,"generation":1,"name":{"fr":"Bulbizarre","en":"Bulbasaur","jp":"フシギダネ"},
               "sprites":{"regular":"https://evil.example/image.png"},
               "types":[{"name":"Plante","image":"x"},{"name":"Poison","image":"y"}]}"""
        )

        val pokemon = dto.toDomain()

        assertEquals(1, pokemon.id)
        assertEquals("Bulbizarre", pokemon.nameFr)
        assertEquals("Bulbasaur", pokemon.nameEn)
        assertEquals("https://raw.githubusercontent.com/Yarkis01/TyraDex/images/sprites/1/regular.png", pokemon.imageUrl)
        assertEquals(listOf("grass", "poison"), pokemon.types)
        assertEquals("Bulbasaur", dto.toSummary().name)
        assertEquals(pokemon.imageUrl, dto.toSummary().imageUrl)
    }

    @Test
    fun accentedFrenchTypesAreConverted() {
        val dto = PokeApiJson.decodeFromString<PokemonDto>(
            """{"pokedex_id":25,"name":{"fr":"Pikachu","en":"Pikachu"},"sprites":{"regular":"r"},
               "types":[{"name":"Électrik"},{"name":"Fée"},{"name":"Ténèbres"}]}"""
        )

        assertEquals(listOf("electric", "fairy", "dark"), dto.toDomain().types)
    }

    @Test
    fun nullOrMissingTypesAreAccepted() {
        val withNull = PokeApiJson.decodeFromString<PokemonDto>(
            """{"pokedex_id":0,"name":{"fr":"MissingNo.","en":"MissingNo."},"sprites":{"regular":"r"},"types":null}"""
        )
        val missing = PokeApiJson.decodeFromString<PokemonDto>(
            """{"pokedex_id":0,"name":{"fr":"MissingNo.","en":"MissingNo."},"sprites":{"regular":"r"}}"""
        )

        assertEquals(emptyList(), withNull.toDomain().types)
        assertEquals(emptyList(), missing.toDomain().types)
    }

    @Test
    fun namesAreTrimmedAndBounded() {
        val long = "A".repeat(200)
        val dto = PokeApiJson.decodeFromString<PokemonDto>(
            """{"pokedex_id":2,"name":{"fr":"  Herbizarre ","en":"$long"},"sprites":{"regular":"r"}}"""
        )

        assertEquals("Herbizarre", dto.toDomain().nameFr)
        assertEquals(64, dto.toDomain().nameEn.length)
    }
}
