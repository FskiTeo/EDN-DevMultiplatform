package fr.m2.pokequiz.ui.quiz

import fr.m2.pokequiz.data.FakePokemonRepository
import fr.m2.pokequiz.data.InMemoryScoreRepository
import fr.m2.pokequiz.data.InMemoryUserPrefsRepository
import fr.m2.pokequizz.domain.QUESTIONS_PER_GAME
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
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
import kotlin.test.assertTrue
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TestTimeSource

@OptIn(ExperimentalCoroutinesApi::class)
class QuizViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val timeSource = TestTimeSource()
    private val scores = InMemoryScoreRepository()
    private var prefs = InMemoryUserPrefsRepository()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun TestScope.startedViewModel(): QuizViewModel {
        val vm = QuizViewModel(FakePokemonRepository(latency = Duration.ZERO), scores, prefs, timeSource)
        runCurrent()
        return vm
    }

    private fun QuizViewModel.question() = assertIs<QuizUiState.Question>(state.value)

    @Test
    fun startsOnTheFirstQuestion() = runTest(dispatcher) {
        val vm = startedViewModel()

        val question = vm.question()
        assertEquals(0, question.index)
        assertEquals(QUESTIONS_PER_GAME, question.total)
        assertEquals("", question.input)
        assertNull(question.hint)
        vm.onSubmit()
    }

    @Test
    fun exposesTheImageUrlsOfTheGame() = runTest(dispatcher) {
        val vm = startedViewModel()

        val urls = vm.imageUrls.value
        assertEquals(QUESTIONS_PER_GAME, urls.toSet().size)
        assertEquals(vm.question().pokemon.imageUrl, urls.first())
        vm.onSubmit()
    }

    @Test
    fun inputAndHintUpdateTheQuestion() = runTest(dispatcher) {
        val vm = startedViewModel()

        vm.onInputChange("pika")
        vm.onHint()

        val question = vm.question()
        assertEquals("pika", question.input)
        assertEquals(question.pokemon.nameFr.first().uppercase(), question.hint)
        vm.onSubmit()
    }

    @Test
    fun fastCorrectAnswerEarnsTheBonus() = runTest(dispatcher) {
        val vm = startedViewModel()
        vm.onInputChange(vm.question().pokemon.nameFr)
        timeSource += 4.seconds

        vm.onSubmit()

        val reveal = assertIs<QuizUiState.Reveal>(vm.state.value)
        assertTrue(reveal.result.correct)
        assertEquals(11, reveal.result.points)
        assertEquals(0, reveal.index)
        assertFalse(reveal.isLast)
    }

    @Test
    fun slowAnswerWithHintEarnsFivePoints() = runTest(dispatcher) {
        val vm = startedViewModel()
        vm.onHint()
        vm.onInputChange(vm.question().pokemon.nameFr)
        timeSource += 12.seconds

        vm.onSubmit()

        assertEquals(5, assertIs<QuizUiState.Reveal>(vm.state.value).result.points)
    }

    @Test
    fun chronoTicksWhileOnAQuestion() = runTest(dispatcher) {
        val vm = startedViewModel()
        timeSource += 3.seconds

        dispatcher.scheduler.advanceTimeBy(150)
        dispatcher.scheduler.runCurrent()

        assertEquals(3.seconds, vm.question().elapsed)
        vm.onSubmit()
    }

    @Test
    fun fullGameEndsSavedWithTheScoreInTheLeaderboard() = runTest(dispatcher) {
        val vm = startedViewModel()
        repeat(QUESTIONS_PER_GAME) {
            vm.onInputChange(vm.question().pokemon.nameFr)
            vm.onSubmit()
            vm.onNext()
        }
        assertIs<QuizUiState.EnterPseudo>(vm.state.value)

        vm.onPseudoChange("  Sacha  ")
        vm.onSavePseudo()
        runCurrent()

        val saved = assertIs<QuizUiState.Saved>(vm.state.value)
        val leaderboard = scores.leaderboard().first()
        assertEquals(saved.scoreId, leaderboard.single().id)
        assertEquals("Sacha", leaderboard.single().pseudo)
        assertEquals(QUESTIONS_PER_GAME * 11, leaderboard.single().points)
        assertEquals("Sacha", prefs.lastPseudo.first())
    }

    @Test
    fun questionCountComesFromPreferences() = runTest(dispatcher) {
        prefs = InMemoryUserPrefsRepository(initialQuestionCount = 10)
        val vm = startedViewModel()

        assertEquals(10, vm.question().total)
        vm.onSubmit()
    }

    @Test
    fun bestStreakIsSavedWithTheScore() = runTest(dispatcher) {
        val vm = startedViewModel()
        val answers = listOf(true, true, false, true, true)
        answers.forEach { correct ->
            vm.onInputChange(if (correct) vm.question().pokemon.nameFr else "x")
            vm.onSubmit()
            vm.onNext()
        }
        vm.onPseudoChange("Sacha")
        vm.onSavePseudo()
        runCurrent()

        assertEquals(2, scores.leaderboard().first().single().bestStreak)
    }

    @Test
    fun pseudoIsPrefilledWithTheLastSavedOne() = runTest(dispatcher) {
        prefs = InMemoryUserPrefsRepository(initialPseudo = "Ondine")
        val vm = startedViewModel()
        repeat(QUESTIONS_PER_GAME) {
            vm.onSubmit()
            vm.onNext()
        }

        assertEquals("Ondine", assertIs<QuizUiState.EnterPseudo>(vm.state.value).pseudo)
    }

    @Test
    fun pseudoIsEmptyWithoutSavedPreference() = runTest(dispatcher) {
        val vm = startedViewModel()
        repeat(QUESTIONS_PER_GAME) {
            vm.onSubmit()
            vm.onNext()
        }

        assertEquals("", assertIs<QuizUiState.EnterPseudo>(vm.state.value).pseudo)
    }

    @Test
    fun invalidPseudosAreRejected() = runTest(dispatcher) {
        val vm = startedViewModel()
        repeat(QUESTIONS_PER_GAME) {
            vm.onSubmit()
            vm.onNext()
        }

        vm.onPseudoChange("   ")
        vm.onSavePseudo()
        assertEquals(PseudoError.Blank, assertIs<QuizUiState.EnterPseudo>(vm.state.value).error)

        vm.onPseudoChange("A".repeat(QuizViewModel.MAX_PSEUDO_LENGTH + 1))
        assertNull(assertIs<QuizUiState.EnterPseudo>(vm.state.value).error)
        vm.onSavePseudo()
        runCurrent()
        assertEquals(PseudoError.TooLong, assertIs<QuizUiState.EnterPseudo>(vm.state.value).error)
        assertTrue(scores.leaderboard().first().isEmpty())
    }

    @Test
    fun actionsInTheWrongStateAreIgnored() = runTest(dispatcher) {
        val vm = startedViewModel()
        vm.onNext()
        vm.onSavePseudo()
        assertIs<QuizUiState.Question>(vm.state.value)

        vm.onSubmit()
        val reveal = vm.state.value
        vm.onSubmit()
        vm.onInputChange("ignored")

        assertEquals(reveal, vm.state.value)
    }
}
