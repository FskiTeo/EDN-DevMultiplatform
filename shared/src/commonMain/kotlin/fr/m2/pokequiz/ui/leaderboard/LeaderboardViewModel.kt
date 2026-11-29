package fr.m2.pokequiz.ui.leaderboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.m2.pokequizz.domain.Score
import fr.m2.pokequizz.domain.ScoreRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class LeaderboardRow(val rank: Int, val score: Score, val highlighted: Boolean)

data class LeaderboardUiState(
    val rows: List<LeaderboardRow> = emptyList(),
    val isLoading: Boolean = true,
)

class LeaderboardViewModel(
    scores: ScoreRepository,
    private val highlightScoreId: Long?,
) : ViewModel() {
    val state: StateFlow<LeaderboardUiState> = scores.leaderboard()
        .map { list ->
            LeaderboardUiState(
                rows = list.mapIndexed { index, score ->
                    LeaderboardRow(
                        rank = index + 1,
                        score = score,
                        highlighted = score.id == highlightScoreId,
                    )
                },
                isLoading = false,
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LeaderboardUiState())
}
