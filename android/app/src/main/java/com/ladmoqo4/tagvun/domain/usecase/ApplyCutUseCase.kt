package com.ladmoqo4.tagvun.domain.usecase

import com.ladmoqo4.tagvun.domain.model.CellState
import com.ladmoqo4.tagvun.domain.model.CutPlane
import com.ladmoqo4.tagvun.domain.model.StoneGrid
import com.ladmoqo4.tagvun.domain.model.removedIndices

class ApplyCutUseCase {

    operator fun invoke(grid: StoneGrid, plane: CutPlane): StoneGrid {
        val cells = grid.cells.toMutableList()
        for (index in grid.removedIndices(plane)) cells[index] = CellState.EMPTY
        return StoneGrid(cells, grid.size)
    }
}
