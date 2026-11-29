package fr.m2.pokequiz.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert

@Dao
interface PokemonCacheDao {
    @Query("SELECT * FROM pokemon_cache WHERE id = :id")
    suspend fun byId(id: Int): CachedPokemonEntity?

    @Upsert
    suspend fun upsert(entity: CachedPokemonEntity)

    @Query("SELECT COUNT(*) FROM pokemon_cache")
    suspend fun count(): Int

    @Query("SELECT * FROM pokemon_cache ORDER BY RANDOM() LIMIT :count")
    suspend fun random(count: Int): List<CachedPokemonEntity>
}
