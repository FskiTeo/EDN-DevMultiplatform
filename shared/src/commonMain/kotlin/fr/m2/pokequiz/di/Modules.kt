package fr.m2.pokequiz.di

import fr.m2.pokequiz.data.remote.PokeApiClient
import fr.m2.pokequiz.data.remote.RemotePokemonRepository
import fr.m2.pokequiz.data.remote.createHttpClient
import fr.m2.pokequiz.ui.HomeViewModel
import fr.m2.pokequiz.ui.leaderboard.LeaderboardViewModel
import fr.m2.pokequiz.ui.pokedex.PokedexViewModel
import fr.m2.pokequiz.ui.pokedex.PokemonDetailViewModel
import fr.m2.pokequiz.ui.quiz.QuizViewModel
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

fun dataModule(enableLogging: Boolean) = module {
    single { createHttpClient(get(), enableLogging = enableLogging) }
    singleOf(::PokeApiClient)
    single { RemotePokemonRepository(get()) }
}

val viewModelModule = module {
    viewModelOf(::HomeViewModel)
    viewModelOf(::PokedexViewModel)
    viewModel { params -> PokemonDetailViewModel(params.get(), get()) }
    viewModel { QuizViewModel(repo = get(), scores = get(), prefs = get()) }
    viewModel { params -> LeaderboardViewModel(get(), params.getOrNull()) }
}

fun appModules(isDebug: Boolean = false) =
    listOf(platformModule, dataModule(isDebug), storageModule, viewModelModule)
