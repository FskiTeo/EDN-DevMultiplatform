package fr.m2.pokequiz.ui.pokedex

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.m2.pokequiz.ui.UiError
import fr.m2.pokequiz.ui.toUiError
import fr.m2.pokequizz.domain.AnswerChecker
import fr.m2.pokequizz.domain.PokemonRepository
import fr.m2.pokequizz.domain.PokemonSummary
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

data class PokedexUiState(
    val items: List<PokemonSummary> = emptyList(),
    val isLoading: Boolean = true,
    val error: UiError? = null,
    val endReached: Boolean = false,
)

class PokedexViewModel(private val repo: PokemonRepository) : ViewModel() {
    val state: StateFlow<PokedexUiState>
        field = MutableStateFlow(PokedexUiState())

    val query: StateFlow<String>
        field = MutableStateFlow("")

    @OptIn(FlowPreview::class)
    val visibleItems: StateFlow<List<PokemonSummary>> =
        combine(state, query.debounce { if (it.isBlank()) Duration.ZERO else SEARCH_DEBOUNCE }) { s, q ->
            val needle = AnswerChecker.normalize(q)
            if (needle.isEmpty()) s.items else s.items.filter { AnswerChecker.normalize(it.name).contains(needle) }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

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

    fun onQueryChange(text: String) {
        query.value = text
    }

    companion object {
        const val PAGE_SIZE = 50
        val SEARCH_DEBOUNCE = 300.milliseconds
    }
}
