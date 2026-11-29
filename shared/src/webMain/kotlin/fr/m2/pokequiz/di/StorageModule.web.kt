package fr.m2.pokequiz.di

import fr.m2.pokequiz.data.InMemoryScoreRepository
import fr.m2.pokequiz.data.InMemoryUserPrefsRepository
import fr.m2.pokequiz.data.remote.RemotePokemonRepository
import fr.m2.pokequizz.domain.PokemonRepository
import fr.m2.pokequizz.domain.ScoreRepository
import fr.m2.pokequizz.domain.UserPrefsRepository
import org.koin.core.module.Module
import org.koin.dsl.module

actual val storageModule: Module = module {
    single<PokemonRepository> { get<RemotePokemonRepository>() }
    single<ScoreRepository> { InMemoryScoreRepository() }
    single<UserPrefsRepository> { InMemoryUserPrefsRepository() }
}
