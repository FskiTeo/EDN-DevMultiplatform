package fr.m2.pokequiz.ui.pokedex

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.m2.pokequiz.ui.CenteredLoader
import fr.m2.pokequiz.ui.ErrorContent

@Composable
fun PokedexRoute(viewModel: PokedexViewModel, onClick: (Int) -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    when {
        state.items.isEmpty() && state.isLoading -> CenteredLoader()
        state.items.isEmpty() && state.error != null -> ErrorContent(onRetry = viewModel::load)
        else -> PokedexScreen(items = state.items, onClick = onClick)
    }
}
