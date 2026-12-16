package com.ladmoqo4.tagvun.presentation.workshop

data class ToolRow(
    val id: String,
    val nameRes: Int,
    val cuts: Int,
    val stressPerCut: Int,
    val inspects: Int,
    val price: Int,
    val unlocked: Boolean,
    val active: Boolean,
    val affordable: Boolean
)

data class WorkshopUiState(
    val dust: Int,
    val tools: List<ToolRow>,
    val allUnlocked: Boolean
)
