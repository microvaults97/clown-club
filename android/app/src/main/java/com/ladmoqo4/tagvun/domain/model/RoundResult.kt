package com.ladmoqo4.tagvun.domain.model

enum class Outcome {
    APPRAISED,
    UNCUT,
    SHATTERED
}

data class RoundResult(
    val outcome: Outcome,
    val gemId: String,
    val gemNameRes: Int,
    val gemTint: Long,
    val carat: Double,
    val clarity: Int,
    val symmetry: Double,
    val facets: Int,
    val targetFacets: Int,
    val dust: Int,
    val gemAwarded: Boolean,
    val duplicate: Boolean
)
