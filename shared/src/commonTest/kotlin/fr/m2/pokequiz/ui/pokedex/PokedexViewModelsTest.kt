package fr.m2.pokequiz.ui.pokedex

import fr.m2.pokequiz.data.FakePokemonRepository
import fr.m2.pokequiz.data.FakePokemons
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.time.Duration

@OptIn(ExperimentalCoroutinesApi::class)
class PokedexViewModelsTest {
    private val dispatcher = StandardTestDispatcher()
    private val repository = FakePokemonRepository(latency = Duration.ZERO)

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun pokedexLoadsTheFirstPage() = runTest(dispatcher) {
        val vm = PokedexViewModel(repository)
        runCurrent()

        val state = vm.state.value
        assertFalse(state.isLoading)
        assertNull(state.error)
        assertEquals(FakePokemons.all.map { it.id }, state.items.map { it.id })
    }

    @Test
    fun searchFiltersIgnoringCaseAndAccentsAfterDebounce() = runTest(dispatcher) {
        val vm = PokedexViewModel(repository)
        backgroundScope.launch { vm.visibleItems.collect {} }
        runCurrent()

        vm.onQueryChange("  PIKâ ")
        advanceTimeBy(100)
        runCurrent()
        assertEquals(FakePokemons.all.size, vm.visibleItems.value.size)

        advanceTimeBy(300)
        runCurrent()
        assertEquals(listOf(25), vm.visibleItems.value.map { it.id })
        assertEquals(FakePokemons.all.size, vm.state.value.items.size)
    }

    @Test
    fun clearingTheSearchShowsEverythingImmediately() = runTest(dispatcher) {
        val vm = PokedexViewModel(repository)
        backgroundScope.launch { vm.visibleItems.collect {} }
        runCurrent()

        vm.onQueryChange("eev")
        advanceTimeBy(400)
        runCurrent()
        vm.onQueryChange("")
        runCurrent()

        assertEquals(FakePokemons.all.size, vm.visibleItems.value.size)
    }

    @Test
    fun detailLoadsTheRequestedPokemon() = runTest(dispatcher) {
        val vm = PokemonDetailViewModel(25, repository)
        runCurrent()

        assertEquals(FakePokemons.pikachu, assertIs<PokemonDetailUiState.Success>(vm.state.value).pokemon)
    }

    @Test
    fun detailExposesAnErrorForUnknownId() = runTest(dispatcher) {
        val vm = PokemonDetailViewModel(999, repository)
        runCurrent()

        assertIs<PokemonDetailUiState.Error>(vm.state.value)
    }
}
