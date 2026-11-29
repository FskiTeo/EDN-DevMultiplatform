package fr.m2.pokequiz.ui.pokedex

import fr.m2.pokequizz.domain.Pokemon
import fr.m2.pokequizz.domain.PokemonRepository
import fr.m2.pokequizz.domain.PokemonSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

private class PagedRepository(private val total: Int) : PokemonRepository {
    var failNext = false
    var pageCalls = 0

    override suspend fun speciesCount() = total
    override suspend fun pokemon(id: Int): Pokemon = error("unused")
    override suspend fun randomPokemons(count: Int): List<Pokemon> = error("unused")
    override suspend fun page(offset: Int, limit: Int): List<PokemonSummary> {
        pageCalls++
        if (failNext) {
            failNext = false
            error("offline")
        }
        return (1..total).drop(offset).take(limit).map { PokemonSummary(it, "P$it", "url$it") }
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class PokedexPaginationTest {
    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun pagesAreAppendedUntilTheEnd() = runTest(dispatcher) {
        val vm = PokedexViewModel(PagedRepository(total = 120))
        runCurrent()
        assertEquals(50, vm.state.value.items.size)
        assertFalse(vm.state.value.endReached)

        vm.loadNextPage()
        runCurrent()
        vm.loadNextPage()
        runCurrent()

        assertEquals((1..120).toList(), vm.state.value.items.map { it.id })
        assertTrue(vm.state.value.endReached)
    }

    @Test
    fun noRequestOnceTheEndIsReached() = runTest(dispatcher) {
        val repo = PagedRepository(total = 10)
        val vm = PokedexViewModel(repo)
        runCurrent()

        vm.loadNextPage()
        runCurrent()

        assertEquals(1, repo.pageCalls)
    }

    @Test
    fun concurrentCallsLoadASinglePage() = runTest(dispatcher) {
        val repo = PagedRepository(total = 200)
        val vm = PokedexViewModel(repo)
        runCurrent()

        vm.loadNextPage()
        vm.loadNextPage()
        runCurrent()

        assertEquals(2, repo.pageCalls)
        assertEquals(100, vm.state.value.items.size)
    }

    @Test
    fun errorKeepsItemsAndRetryLoadsTheSamePage() = runTest(dispatcher) {
        val repo = PagedRepository(total = 120)
        val vm = PokedexViewModel(repo)
        runCurrent()

        repo.failNext = true
        vm.loadNextPage()
        runCurrent()
        assertNotNull(vm.state.value.error)
        assertEquals(50, vm.state.value.items.size)

        vm.loadNextPage()
        runCurrent()
        assertNull(vm.state.value.error)
        assertEquals((1..100).toList(), vm.state.value.items.map { it.id })
    }
}
