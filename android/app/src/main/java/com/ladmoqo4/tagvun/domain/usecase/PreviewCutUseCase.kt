package com.ladmoqo4.tagvun.domain.usecase

import com.ladmoqo4.tagvun.core.config.GameConfig
import com.ladmoqo4.tagvun.domain.model.CellState
import com.ladmoqo4.tagvun.domain.model.CutPlane
import com.ladmoqo4.tagvun.domain.model.CutPreview
import com.ladmoqo4.tagvun.domain.model.StoneGrid
import com.ladmoqo4.tagvun.domain.model.removedIndices

class PreviewCutUseCase {

    operator fun invoke(grid: StoneGrid, plane: CutPlane?, stressPerCut: Int): CutPreview {
        if (plane == null) return CutPreview.NONE
        val removed = grid.removedIndices(plane)
        if (removed.isEmpty()) return CutPreview.NONE
        val flawsRemoved = removed.count { grid.cells[it] == CellState.FLAW }
        val adjacent = countAdjacentFlaws(grid, removed)
        val heavy = removed.size * 100 > grid.mass * GameConfig.HEAVY_PASS_PERCENT
        var delta = stressPerCut +
            GameConfig.STRESS_PER_ADJACENT_FLAW * adjacent -
            GameConfig.STRESS_RELIEF_PER_FLAW * flawsRemoved
        if (heavy) delta += GameConfig.HEAVY_PASS_STRESS
        return CutPreview(
            cellsRemoved = removed.size,
            flawsRemoved = flawsRemoved,
            stressDelta = delta,
            countsAsFacet = removed.size >= GameConfig.CELLS_PER_FACET
        )
    }

    private fun countAdjacentFlaws(grid: StoneGrid, removed: Set<Int>): Int {
        val size = grid.size
        var count = 0
        for (y in 0 until size) {
            for (x in 0 until size) {
                val index = y * size + x
                if (grid.cells[index] != CellState.FLAW || removed.contains(index)) continue
                var touching = false
                for (dy in -1..1) {
                    for (dx in -1..1) {
                        if (dx == 0 && dy == 0) continue
                        val nx = x + dx
                        val ny = y + dy
                        if (nx !in 0 until size || ny !in 0 until size) continue
                        if (removed.contains(ny * size + nx)) touching = true
                    }
                }
                if (touching) count += 1
            }
        }
        return count
    }
}
