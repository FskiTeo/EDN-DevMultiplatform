package fr.m2.pokequiz.data.local

import androidx.room.AutoMigration
import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

@Database(
    entities = [ScoreEntity::class, CachedPokemonEntity::class],
    version = 2,
    autoMigrations = [AutoMigration(from = 1, to = 2)],
)
@ConstructedBy(PokeQuizDatabaseConstructor::class)
abstract class PokeQuizDatabase : RoomDatabase() {
    abstract fun scoreDao(): ScoreDao
    abstract fun pokemonCacheDao(): PokemonCacheDao
}

@Suppress("KotlinNoActualForExpect")
expect object PokeQuizDatabaseConstructor : RoomDatabaseConstructor<PokeQuizDatabase> {
    override fun initialize(): PokeQuizDatabase
}

fun buildPokeQuizDatabase(builder: RoomDatabase.Builder<PokeQuizDatabase>): PokeQuizDatabase =
    builder
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()
