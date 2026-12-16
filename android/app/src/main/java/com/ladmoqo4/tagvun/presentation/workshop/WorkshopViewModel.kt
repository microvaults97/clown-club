package com.ladmoqo4.tagvun.presentation.workshop

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ladmoqo4.tagvun.domain.model.ProgressSnapshot
import com.ladmoqo4.tagvun.domain.repository.ProgressRepository
import com.ladmoqo4.tagvun.domain.usecase.UnlockToolUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class WorkshopViewModel(
    private val repository: ProgressRepository,
    private val unlockTool: UnlockToolUseCase
) : ViewModel() {

    val state: StateFlow<WorkshopUiState> = repository.snapshot
        .map { build(it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = build(repository.snapshot.value)
        )

    fun select(toolId: String) {
        repository.selectTool(toolId)
    }

    fun unlock(toolId: String) {
        unlockTool(toolId)
    }

    private fun build(snapshot: ProgressSnapshot): WorkshopUiState {
        val rows = repository.tools().map { tool ->
            val unlocked = snapshot.unlockedToolIds.contains(tool.id)
            ToolRow(
                id = tool.id,
                nameRes = tool.nameRes,
                cuts = tool.cuts,
                stressPerCut = tool.stressPerCut,
                inspects = tool.inspects,
                price = tool.price,
                unlocked = unlocked,
                active = snapshot.activeToolId == tool.id,
                affordable = !unlocked && snapshot.dust >= tool.price
            )
        }
        return WorkshopUiState(
            dust = snapshot.dust,
            tools = rows,
            allUnlocked = rows.all { it.unlocked }
        )
    }
}
