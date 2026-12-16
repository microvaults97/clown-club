package com.ladmoqo4.tagvun.domain.model

data class StoneGrid(val cells: List<CellState>, val size: Int) {

    fun at(x: Int, y: Int): CellState =
        if (x in 0 until size && y in 0 until size) cells[y * size + x] else CellState.EMPTY

    fun isOccupied(x: Int, y: Int): Boolean = at(x, y) != CellState.EMPTY

    val mass: Int get() = cells.count { it != CellState.EMPTY }

    val flaws: Int get() = cells.count { it == CellState.FLAW }

    fun occupiedPoints(): List<Pair<Int, Int>> {
        val points = ArrayList<Pair<Int, Int>>()
        for (y in 0 until size) {
            for (x in 0 until size) {
                if (at(x, y) != CellState.EMPTY) points.add(x to y)
            }
        }
        return points
    }

    companion object {
        fun empty(size: Int): StoneGrid = StoneGrid(List(size * size) { CellState.EMPTY }, size)
    }
}
