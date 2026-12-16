package com.ladmoqo4.tagvun.presentation.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ladmoqo4.tagvun.domain.model.GameSettings
import com.ladmoqo4.tagvun.domain.model.ProgressSnapshot
import com.ladmoqo4.tagvun.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class MenuViewModel(
    private val repository: ProgressRepository
) : ViewModel() {

    private val dialog = MutableStateFlow(MenuDialog.NONE)

    val state: StateFlow<MenuUiState> =
        combine(repository.snapshot, dialog) { snapshot, open -> build(snapshot, open) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.Eagerly,
                initialValue = build(repository.snapshot.value, MenuDialog.NONE)
            )

    fun openRules() {
        dialog.value = MenuDialog.RULES
    }

    fun openSettings() {
        dialog.value = MenuDialog.SETTINGS
    }

    fun closeDialog() {
        dialog.value = MenuDialog.NONE
    }

    fun setAssistMarkers(enabled: Boolean) {
        repository.updateSettings(current().copy(assistMarkers = enabled))
    }

    fun setPlaneGuides(enabled: Boolean) {
        repository.updateSettings(current().copy(planeGuides = enabled))
    }

    fun setCutConfirm(enabled: Boolean) {
        repository.updateSettings(current().copy(cutConfirm = enabled))
    }

    private fun current(): GameSettings = repository.snapshot.value.settings

    private fun build(snapshot: ProgressSnapshot, open: MenuDialog): MenuUiState {
        val gem = repository.nextGem()
        val tool = repository.activeTool()
        return MenuUiState(
            dust = snapshot.dust,
            bestScore = snapshot.bestScore,
            gemsOwned = snapshot.collection.size,
            gemsTotal = repository.gems().size,
            nextGemNameRes = gem.nameRes,
            nextGemFacets = gem.targetFacets,
            toolNameRes = tool.nameRes,
            toolCuts = tool.cuts,
            dialog = open,
            settings = snapshot.settings
        )
    }
}
