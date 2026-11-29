package fr.m2.pokequiz.ui.pokedex

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.m2.pokequiz.ui.UiError
import fr.m2.pokequiz.ui.toUiError
import fr.m2.pokequizz.domain.AnswerChecker
import fr.m2.pokequizz.domain.PokemonRepository
import fr.m2.pokequizz.domain.PokemonSummary
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PokedexUiState(
    val items: List<PokemonSummary> = emptyList(),
    val isLoading: Boolean = true,
    val error: UiError? = null,
    val endReached: Boolean = false,
    val query: String = "",
) {
    val visibleItems: List<PokemonSummary>
        get() {
            val q = AnswerChecker.normalize(query)
            return if (q.isEmpty()) items else items.filter { AnswerChecker.normalize(it.name).contains(q) }
        }
}

class PokedexViewModel(private val repo: PokemonRepository) : ViewModel() {
    val state: StateFlow<PokedexUiState>
        field = MutableStateFlow(PokedexUiState())

    private var loadJob: Job? = null

    init { loadNextPage() }

    fun loadNextPage() {
        if (loadJob?.isActive == true || state.value.endReached) return
        loadJob = viewModelScope.launch {
            state.update { it.copy(isLoading = true, error = null) }
            try {
                val page = repo.page(offset = state.value.items.size, limit = PAGE_SIZE)
                state.update {
                    it.copy(
                        items = (it.items + page).distinctBy { p -> p.id },
                        isLoading = false,
                        endReached = page.size < PAGE_SIZE,
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                state.update { it.copy(isLoading = false, error = e.toUiError()) }
            }
        }
    }

    fun onQueryChange(query: String) {
        state.update { it.copy(query = query) }
    }

    companion object {
        const val PAGE_SIZE = 50
    }
}
