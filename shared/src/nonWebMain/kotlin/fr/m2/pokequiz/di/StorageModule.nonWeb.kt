package fr.m2.pokequiz.di

import fr.m2.pokequiz.data.local.DataStoreUserPrefsRepository
import fr.m2.pokequiz.data.local.PokeQuizDatabase
import fr.m2.pokequiz.data.local.RoomScoreRepository
import fr.m2.pokequiz.data.local.buildPokeQuizDatabase
import fr.m2.pokequizz.domain.ScoreRepository
import fr.m2.pokequizz.domain.UserPrefsRepository
import org.koin.core.module.Module
import org.koin.dsl.module

actual val storageModule: Module = module {
    single { buildPokeQuizDatabase(get()) }
    single { get<PokeQuizDatabase>().scoreDao() }
    single { get<PokeQuizDatabase>().pokemonCacheDao() }
    single<ScoreRepository> { RoomScoreRepository(get()) }
    single<UserPrefsRepository> { DataStoreUserPrefsRepository(get()) }
}
