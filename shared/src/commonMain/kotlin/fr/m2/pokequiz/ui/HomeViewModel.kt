package fr.m2.pokequiz.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.m2.pokequizz.domain.QUESTIONS_PER_GAME
import fr.m2.pokequizz.domain.UserPrefsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(private val prefs: UserPrefsRepository) : ViewModel() {

    val questionCount: StateFlow<Int> = prefs.questionCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), QUESTIONS_PER_GAME)

    fun onQuestionCountChange(count: Int) {
        viewModelScope.launch { prefs.setQuestionCount(count) }
    }
}
