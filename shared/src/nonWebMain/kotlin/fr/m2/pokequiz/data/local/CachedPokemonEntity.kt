package fr.m2.pokequiz.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pokemon_cache")
data class CachedPokemonEntity(
    @PrimaryKey val id: Int,
    val nameFr: String,
    val nameEn: String,
    val imageUrl: String,
    val typesCsv: String,
    val cachedAtEpochMs: Long,
)
