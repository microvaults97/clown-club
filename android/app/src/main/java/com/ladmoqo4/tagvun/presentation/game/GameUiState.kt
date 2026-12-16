package com.ladmoqo4.tagvun.presentation.game

import com.ladmoqo4.tagvun.core.config.GameConfig
import com.ladmoqo4.tagvun.domain.model.CutPlane
import com.ladmoqo4.tagvun.domain.model.CutPreview
import com.ladmoqo4.tagvun.domain.model.RoundResult
import com.ladmoqo4.tagvun.domain.model.StoneGrid

enum class GamePhase {
    IDLE,
    INSPECTING,
    CUTTING,
    SHATTERING,
    ENDED
}

data class GameUiState(
    val grid: StoneGrid = StoneGrid.empty(GameConfig.GRID_SIZE),
    val orientation: Int = 0,
    val planes: List<CutPlane> = emptyList(),
    val planeIndex: Int = 0,
    val preview: CutPreview = CutPreview.NONE,
    val pendingRemoved: Set<Int> = emptySet(),
    val carat: Double = 0.0,
    val clarity: Int = 100,
    val stress: Int = 0,
    val cutsLeft: Int = 0,
    val facets: Int = 0,
    val targetFacets: Int = 0,
    val gemNameRes: Int = 0,
    val inspectCharges: Int = 0,
    val inspectActive: Boolean = false,
    val phase: GamePhase = GamePhase.IDLE,
    val paused: Boolean = false,
    val assistMarkers: Boolean = false,
    val planeGuides: Boolean = true,
    val cutConfirm: Boolean = true,
    val confirmPending: Boolean = false,
    val ready: Boolean = false,
    val seed: Long = 0L
) {
    val selectedPlane: CutPlane? get() = planes.getOrNull(planeIndex)

    val projectedStress: Int
        get() = (stress + preview.stressDelta).coerceIn(0, GameConfig.MAX_STRESS)

    val controlsEnabled: Boolean
        get() = ready && !paused && (phase == GamePhase.IDLE || phase == GamePhase.INSPECTING)

    val revealFlaws: Boolean get() = assistMarkers || inspectActive
}

sealed interface GameEvent {
    data class Finished(val result: RoundResult) : GameEvent
}
