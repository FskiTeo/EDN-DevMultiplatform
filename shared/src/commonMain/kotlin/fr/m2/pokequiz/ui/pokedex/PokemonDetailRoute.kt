package fr.m2.pokequiz.ui.pokedex

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.m2.pokequiz.ui.CenteredLoader
import fr.m2.pokequiz.ui.ErrorContent
import fr.m2.pokequiz.ui.message

@Composable
fun PokemonDetailRoute(viewModel: PokemonDetailViewModel, onBack: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    when (val s = state) {
        PokemonDetailUiState.Loading -> CenteredLoader()
        is PokemonDetailUiState.Success -> PokemonDetailScreen(pokemon = s.pokemon, onBack = onBack)
        is PokemonDetailUiState.Error -> ErrorContent(onRetry = viewModel::load, message = s.error.message())
    }
}
