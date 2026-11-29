package fr.m2.pokequiz.ui.pokedex

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.m2.pokequiz.ui.UiError
import fr.m2.pokequiz.ui.toUiError
import fr.m2.pokequizz.domain.Pokemon
import fr.m2.pokequizz.domain.PokemonRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed interface PokemonDetailUiState {
    data object Loading : PokemonDetailUiState
    data class Success(val pokemon: Pokemon) : PokemonDetailUiState
    data class Error(val error: UiError) : PokemonDetailUiState
}

class PokemonDetailViewModel(
    private val id: Int,
    private val repo: PokemonRepository,
) : ViewModel() {
    val state: StateFlow<PokemonDetailUiState>
        field = MutableStateFlow<PokemonDetailUiState>(PokemonDetailUiState.Loading)

    init { load() }

    fun load() {
        state.value = PokemonDetailUiState.Loading
        viewModelScope.launch {
            state.value = try {
                PokemonDetailUiState.Success(repo.pokemon(id))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                PokemonDetailUiState.Error(e.toUiError())
            }
        }
    }
}
