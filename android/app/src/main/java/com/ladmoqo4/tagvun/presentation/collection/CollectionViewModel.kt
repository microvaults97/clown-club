package com.ladmoqo4.tagvun.presentation.collection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ladmoqo4.tagvun.domain.model.ProgressSnapshot
import com.ladmoqo4.tagvun.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class CollectionViewModel(
    private val repository: ProgressRepository
) : ViewModel() {

    val state: StateFlow<CollectionUiState> = repository.snapshot
        .map { build(it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = build(repository.snapshot.value)
        )

    private fun build(snapshot: ProgressSnapshot): CollectionUiState {
        val rows = repository.gems().map { gem ->
            val best = snapshot.collection[gem.id] ?: 0
            GemRow(
                id = gem.id,
                nameRes = gem.nameRes,
                owned = best > 0,
                best = best,
                facets = gem.targetFacets,
                tint = gem.tint
            )
        }
        return CollectionUiState(
            rows = rows,
            owned = rows.count { it.owned },
            total = rows.size
        )
    }
}
