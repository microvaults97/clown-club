package com.ladmoqo4.tagvun.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ladmoqo4.tagvun.core.config.GameConfig
import com.ladmoqo4.tagvun.domain.model.CutPlane
import com.ladmoqo4.tagvun.domain.model.Gem
import com.ladmoqo4.tagvun.domain.model.Outcome
import com.ladmoqo4.tagvun.domain.model.StoneGrid
import com.ladmoqo4.tagvun.domain.model.removedIndices
import com.ladmoqo4.tagvun.domain.repository.ProgressRepository
import com.ladmoqo4.tagvun.domain.usecase.ApplyCutUseCase
import com.ladmoqo4.tagvun.domain.usecase.AppraiseRoundUseCase
import com.ladmoqo4.tagvun.domain.usecase.CandidatePlanesUseCase
import com.ladmoqo4.tagvun.domain.usecase.GenerateStoneUseCase
import com.ladmoqo4.tagvun.domain.usecase.PreviewCutUseCase
import com.ladmoqo4.tagvun.domain.usecase.RotateStoneUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GameViewModel(
    private val repository: ProgressRepository,
    private val generateStone: GenerateStoneUseCase,
    private val candidatePlanes: CandidatePlanesUseCase,
    private val rotateStone: RotateStoneUseCase,
    private val previewCut: PreviewCutUseCase,
    private val applyCut: ApplyCutUseCase,
    private val appraiseRound: AppraiseRoundUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(GameUiState())
    val state: StateFlow<GameUiState> = _state.asStateFlow()

    private val eventChannel = Channel<GameEvent>(Channel.BUFFERED)
    val events: Flow<GameEvent> = eventChannel.receiveAsFlow()

    private val anglesUsed = LinkedHashSet<Int>()
    private var activeRound = -1L
    private var currentGem: Gem = repository.nextGem()
    private var stressPerCut = 0
    private var cutJob: Job? = null
    private var inspectJob: Job? = null

    fun prepare(roundId: Long) {
        if (roundId == activeRound) {
            if (_state.value.phase != GamePhase.ENDED) _state.update { it.copy(paused = false) }
            return
        }
        activeRound = roundId
        dealStone(roundId)
    }

    fun rotate() {
        val current = _state.value
        if (!current.controlsEnabled) return
        val rotated = rotateStone(current.grid)
        val planes = candidatePlanes(rotated)
        _state.update {
            it.copy(
                grid = rotated,
                orientation = (it.orientation + 1) % 4,
                planes = planes,
                planeIndex = 0,
                preview = previewCut(rotated, planes.firstOrNull(), stressPerCut)
            )
        }
    }

    fun nextPlane() {
        val current = _state.value
        if (!current.controlsEnabled || current.planes.isEmpty()) return
        val index = (current.planeIndex + 1) % current.planes.size
        _state.update {
            it.copy(
                planeIndex = index,
                preview = previewCut(it.grid, it.planes[index], stressPerCut)
            )
        }
    }

    fun inspect() {
        val current = _state.value
        if (!current.controlsEnabled || current.inspectCharges <= 0) return
        inspectJob?.cancel()
        _state.update {
            it.copy(
                inspectCharges = it.inspectCharges - 1,
                inspectActive = true,
                phase = GamePhase.INSPECTING
            )
        }
        inspectJob = viewModelScope.launch {
            delay(GameConfig.INSPECT_WINDOW_MS)
            _state.update {
                if (it.phase == GamePhase.INSPECTING) {
                    it.copy(inspectActive = false, phase = GamePhase.IDLE)
                } else {
                    it.copy(inspectActive = false)
                }
            }
        }
    }

    fun cut() {
        val current = _state.value
        if (!current.controlsEnabled) return
        val plane = current.selectedPlane ?: return
        if (current.preview.cellsRemoved <= 0) return
        if (current.cutConfirm && current.projectedStress >= GameConfig.RISKY_STRESS) {
            _state.update { it.copy(confirmPending = true) }
            return
        }
        performCut(plane)
    }

    fun confirmCut() {
        val current = _state.value
        val plane = current.selectedPlane ?: return
        performCut(plane)
    }

    fun cancelCut() {
        _state.update { it.copy(confirmPending = false) }
    }

    fun pause() {
        if (_state.value.phase == GamePhase.ENDED) return
        _state.update { it.copy(paused = true) }
    }

    fun resume() {
        _state.update { it.copy(paused = false) }
    }

    private fun dealStone(roundId: Long) {
        cutJob?.cancel()
        inspectJob?.cancel()
        anglesUsed.clear()
        val snapshot = repository.snapshot.value
        val tool = repository.activeTool()
        val gem = repository.nextGem()
        currentGem = gem
        stressPerCut = tool.stressPerCut
        val seed = (snapshot.gemsCutTotal + 1).toLong() * GameConfig.SEED_STONE_PRIME xor
            (roundId * GameConfig.SEED_ATTEMPT_PRIME)
        val grid = generateStone(seed, gem.targetFacets, tool.cuts)
        val planes = candidatePlanes(grid)
        _state.value = GameUiState(
            grid = grid,
            orientation = 0,
            planes = planes,
            planeIndex = 0,
            preview = previewCut(grid, planes.firstOrNull(), stressPerCut),
            pendingRemoved = emptySet(),
            carat = grid.mass * GameConfig.CARAT_PER_CELL,
            clarity = clarityOf(grid),
            stress = 0,
            cutsLeft = tool.cuts,
            facets = 0,
            targetFacets = gem.targetFacets,
            gemNameRes = gem.nameRes,
            inspectCharges = tool.inspects,
            inspectActive = false,
            phase = GamePhase.IDLE,
            paused = false,
            assistMarkers = snapshot.settings.assistMarkers,
            planeGuides = snapshot.settings.planeGuides,
            cutConfirm = snapshot.settings.cutConfirm,
            confirmPending = false,
            ready = true,
            seed = seed
        )
    }

    private fun performCut(plane: CutPlane) {
        val current = _state.value
        val removed = current.grid.removedIndices(plane)
        if (removed.isEmpty()) return
        inspectJob?.cancel()
        _state.update {
            it.copy(
                phase = GamePhase.CUTTING,
                pendingRemoved = removed,
                confirmPending = false,
                inspectActive = false
            )
        }
        cutJob?.cancel()
        cutJob = viewModelScope.launch {
            delay(GameConfig.CUT_ANIM_MS)
            settleCut(plane)
        }
    }

    private suspend fun settleCut(plane: CutPlane) {
        val before = _state.value
        val preview = before.preview
        val grid = applyCut(before.grid, plane)
        anglesUsed.add(plane.angleDeg)
        val stress = (before.stress + preview.stressDelta)
            .coerceIn(0, GameConfig.MAX_STRESS)
        val facets = before.facets + if (preview.countsAsFacet) 1 else 0
        val cutsLeft = before.cutsLeft - 1
        val planes = candidatePlanes(grid)
        _state.update {
            it.copy(
                grid = grid,
                pendingRemoved = emptySet(),
                planes = planes,
                planeIndex = 0,
                preview = previewCut(grid, planes.firstOrNull(), stressPerCut),
                carat = grid.mass * GameConfig.CARAT_PER_CELL,
                clarity = clarityOf(grid),
                stress = stress,
                facets = facets,
                cutsLeft = cutsLeft,
                phase = GamePhase.IDLE
            )
        }
        when {
            stress >= GameConfig.MAX_STRESS || grid.mass < GameConfig.RUINED_MASS -> shatter()
            facets >= before.targetFacets -> finish(Outcome.APPRAISED)
            cutsLeft <= 0 || planes.isEmpty() -> finish(Outcome.UNCUT)
        }
    }

    private suspend fun shatter() {
        _state.update { it.copy(phase = GamePhase.SHATTERING) }
        delay(GameConfig.SHATTER_ANIM_MS)
        finish(Outcome.SHATTERED)
    }

    private suspend fun finish(outcome: Outcome) {
        val current = _state.value
        if (current.phase == GamePhase.ENDED) return
        _state.update { it.copy(phase = GamePhase.ENDED) }
        val owned = repository.snapshot.value.collection.containsKey(currentGem.id)
        val result = appraiseRound(
            outcome = outcome,
            gem = currentGem,
            mass = current.grid.mass,
            flaws = current.grid.flaws,
            facets = current.facets,
            distinctAngles = anglesUsed.size,
            assistMarkers = current.assistMarkers,
            alreadyOwned = owned
        )
        repository.commitRound(result)
        eventChannel.send(GameEvent.Finished(result))
    }

    private fun clarityOf(grid: StoneGrid): Int =
        (100 - GameConfig.STRESS_RELIEF_PER_FLAW * grid.flaws).coerceIn(10, 100)

    override fun onCleared() {
        cutJob?.cancel()
        inspectJob?.cancel()
        super.onCleared()
    }
}
