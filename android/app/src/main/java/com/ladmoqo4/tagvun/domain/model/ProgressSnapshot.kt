package com.ladmoqo4.tagvun.domain.model

data class ProgressSnapshot(
    val dust: Int = 0,
    val bestScore: Int = 0,
    val gemsCutTotal: Int = 0,
    val activeToolId: String = "",
    val unlockedToolIds: Set<String> = emptySet(),
    val collection: Map<String, Int> = emptyMap(),
    val settings: GameSettings = GameSettings()
)
