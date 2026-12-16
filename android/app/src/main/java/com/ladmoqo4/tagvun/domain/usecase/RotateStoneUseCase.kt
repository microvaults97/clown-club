package com.ladmoqo4.tagvun.domain.usecase

import com.ladmoqo4.tagvun.domain.model.CellState
import com.ladmoqo4.tagvun.domain.model.StoneGrid

class RotateStoneUseCase {

    operator fun invoke(grid: StoneGrid): StoneGrid {
        val size = grid.size
        val cells = MutableList(size * size) { CellState.EMPTY }
        for (y in 0 until size) {
            for (x in 0 until size) {
                cells[x * size + (size - 1 - y)] = grid.at(x, y)
            }
        }
        return StoneGrid(cells, size)
    }
}
