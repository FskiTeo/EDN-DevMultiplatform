package fr.m2.pokequiz.ui.pokedex

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.m2.pokequiz.resources.Res
import fr.m2.pokequiz.resources.pokedex_search
import fr.m2.pokequiz.ui.CenteredLoader
import fr.m2.pokequiz.ui.ErrorContent
import fr.m2.pokequiz.ui.message
import org.jetbrains.compose.resources.stringResource

@Composable
fun PokedexRoute(viewModel: PokedexViewModel, onClick: (Int) -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()
    val visibleItems by viewModel.visibleItems.collectAsStateWithLifecycle()
    when {
        state.items.isEmpty() && state.isLoading -> CenteredLoader()
        state.items.isEmpty() && state.error != null -> ErrorContent(
            onRetry = viewModel::loadNextPage,
            message = state.error?.message().orEmpty(),
        )
        else -> Column {
            OutlinedTextField(
                value = query,
                onValueChange = viewModel::onQueryChange,
                label = { Text(stringResource(Res.string.pokedex_search)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .testTag("pokedex_search"),
            )
            val searching = query.isNotBlank()
            PokedexScreen(
                items = visibleItems,
                isLoadingMore = state.isLoading,
                error = state.error,
                endReached = state.endReached || searching,
                onLoadMore = if (searching) ({}) else viewModel::loadNextPage,
                onClick = onClick,
            )
        }
    }
}
