package com.ladmoqo4.tagvun.domain.usecase

import com.ladmoqo4.tagvun.core.config.GameConfig
import com.ladmoqo4.tagvun.domain.model.CutPlane
import com.ladmoqo4.tagvun.domain.model.StoneGrid
import com.ladmoqo4.tagvun.domain.model.removedIndices
import kotlin.math.abs

class CandidatePlanesUseCase {

    operator fun invoke(grid: StoneGrid): List<CutPlane> {
        val strict = collect(grid, GameConfig.MIN_CUT_CELLS, GameConfig.MAX_CUT_CELLS)
        if (strict.isNotEmpty()) return strict
        return collect(grid, 1, grid.mass)
    }

    private fun collect(grid: StoneGrid, minCells: Int, maxCells: Int): List<CutPlane> {
        val points = grid.occupiedPoints()
        if (points.isEmpty()) return emptyList()
        val result = ArrayList<CutPlane>()
        for (angle in CutPlane.ANGLES) {
            val values = points.map { CutPlane.planeValue(angle, it.first, it.second) }
            val options = ArrayList<Pair<CutPlane, Int>>()
            for (offset in values.min()..values.max()) {
                for (above in listOf(true, false)) {
                    val plane = CutPlane(angle, offset, above)
                    val removed = grid.removedIndices(plane).size
                    if (removed in minCells..maxCells && removed < grid.mass) {
                        options.add(plane to removed)
                    }
                }
            }
            if (options.isEmpty()) continue
            val lean = options.minByOrNull { abs(it.second - 6) }?.first
            val wide = options.minByOrNull { abs(it.second - 14) }?.first
            if (lean != null) result.add(lean)
            if (wide != null && wide != lean) result.add(wide)
        }
        return result
    }
}
