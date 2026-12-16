package com.ladmoqo4.tagvun.presentation.gameover

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ladmoqo4.tagvun.domain.model.RoundResult
import com.ladmoqo4.tagvun.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class GameOverUiState(
    val result: RoundResult?,
    val dustTotal: Int,
    val bestScore: Int,
    val gemsOwned: Int,
    val gemsTotal: Int
)

class GameOverViewModel(
    private val repository: ProgressRepository
) : ViewModel() {

    private val shown = MutableStateFlow<RoundResult?>(null)

    val state: StateFlow<GameOverUiState> =
        combine(repository.snapshot, shown) { snapshot, result ->
            GameOverUiState(
                result = result,
                dustTotal = snapshot.dust,
                bestScore = snapshot.bestScore,
                gemsOwned = snapshot.collection.size,
                gemsTotal = repository.gems().size
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = GameOverUiState(
                result = null,
                dustTotal = repository.snapshot.value.dust,
                bestScore = repository.snapshot.value.bestScore,
                gemsOwned = repository.snapshot.value.collection.size,
                gemsTotal = repository.gems().size
            )
        )

    fun present(result: RoundResult) {
        shown.value = result
    }
}
