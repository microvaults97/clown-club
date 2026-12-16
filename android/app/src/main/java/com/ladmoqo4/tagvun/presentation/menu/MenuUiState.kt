package com.ladmoqo4.tagvun.presentation.menu

import com.ladmoqo4.tagvun.domain.model.GameSettings

enum class MenuDialog {
    NONE,
    RULES,
    SETTINGS
}

data class MenuUiState(
    val dust: Int,
    val bestScore: Int,
    val gemsOwned: Int,
    val gemsTotal: Int,
    val nextGemNameRes: Int,
    val nextGemFacets: Int,
    val toolNameRes: Int,
    val toolCuts: Int,
    val dialog: MenuDialog,
    val settings: GameSettings
)
