package com.ladmoqo4.tagvun.presentation.collection

data class GemRow(
    val id: String,
    val nameRes: Int,
    val owned: Boolean,
    val best: Int,
    val facets: Int,
    val tint: Long
)

data class CollectionUiState(
    val rows: List<GemRow>,
    val owned: Int,
    val total: Int
)
