package com.ladmoqo4.tagvun.domain.usecase

import com.ladmoqo4.tagvun.core.config.GameConfig
import com.ladmoqo4.tagvun.domain.model.CellState
import com.ladmoqo4.tagvun.domain.model.FallbackStone
import com.ladmoqo4.tagvun.domain.model.StoneGrid
import com.ladmoqo4.tagvun.domain.model.removedIndices
import kotlin.random.Random

class GenerateStoneUseCase(private val candidates: CandidatePlanesUseCase) {

    operator fun invoke(seed: Long, targetFacets: Int, cutBudget: Int): StoneGrid {
        var attempt = 0
        while (attempt < GameConfig.GENERATOR_ATTEMPTS) {
            val random = Random(seed xor (attempt * GameConfig.SEED_ATTEMPT_PRIME))
            val grid = build(random)
            if (isSolvable(grid, targetFacets, cutBudget)) return grid
            attempt += 1
        }
        return FallbackStone.grid()
    }

    private fun build(random: Random): StoneGrid {
        val size = GameConfig.GRID_SIZE
        val cells = MutableList(size * size) { CellState.EMPTY }
        val target = GameConfig.MIN_STONE_CELLS + random.nextInt(GameConfig.STONE_CELL_SPREAD)
        val centre = size / 2
        val frontier = LinkedHashSet<Int>()
        cells[centre * size + centre] = CellState.STONE
        var count = 1
        pushNeighbours(frontier, cells, centre, centre, size)
        while (count < target && frontier.isNotEmpty()) {
            val list = frontier.toList()
            var best = list[random.nextInt(list.size)]
            repeat(2) {
                val other = list[random.nextInt(list.size)]
                if (distanceFromCentre(other, size) < distanceFromCentre(best, size)) best = other
            }
            frontier.remove(best)
            if (cells[best] == CellState.EMPTY) {
                cells[best] = CellState.STONE
                count += 1
                pushNeighbours(frontier, cells, best % size, best / size, size)
            }
        }
        seedFlaws(cells, size, random)
        return StoneGrid(cells, size)
    }

    private fun seedFlaws(cells: MutableList<CellState>, size: Int, random: Random) {
        val inner = ArrayList<Int>()
        for (y in 1 until size - 1) {
            for (x in 1 until size - 1) {
                val index = y * size + x
                if (cells[index] != CellState.STONE) continue
                val enclosed = cells[index - 1] != CellState.EMPTY &&
                    cells[index + 1] != CellState.EMPTY &&
                    cells[index - size] != CellState.EMPTY &&
                    cells[index + size] != CellState.EMPTY
                if (enclosed) inner.add(index)
            }
        }
        if (inner.isEmpty()) return
        val wanted = GameConfig.MIN_FLAWS + random.nextInt(GameConfig.FLAW_SPREAD)
        val pool = inner.toMutableList()
        var placed = 0
        while (placed < wanted && pool.isNotEmpty()) {
            val pick = pool.removeAt(random.nextInt(pool.size))
            cells[pick] = CellState.FLAW
            placed += 1
        }
    }

    private fun pushNeighbours(
        frontier: MutableSet<Int>,
        cells: List<CellState>,
        x: Int,
        y: Int,
        size: Int
    ) {
        val steps = listOf(1 to 0, -1 to 0, 0 to 1, 0 to -1)
        for (step in steps) {
            val nx = x + step.first
            val ny = y + step.second
            if (nx < 1 || ny < 1 || nx > size - 2 || ny > size - 2) continue
            val index = ny * size + nx
            if (cells[index] == CellState.EMPTY) frontier.add(index)
        }
    }

    private fun distanceFromCentre(index: Int, size: Int): Int {
        val centre = size / 2
        val dx = index % size - centre
        val dy = index / size - centre
        return dx * dx + dy * dy
    }

    private fun isSolvable(grid: StoneGrid, targetFacets: Int, cutBudget: Int): Boolean {
        if (grid.flaws < GameConfig.MIN_FLAWS) return false
        val planes = candidates(grid)
        if (planes.size < targetFacets + 1) return false
        var working = grid
        var used = 0
        while (used < cutBudget && working.flaws > 2) {
            val options = candidates(working)
            if (options.isEmpty()) break
            val best = options.maxByOrNull { plane ->
                working.removedIndices(plane).count { working.cells[it] == CellState.FLAW }
            } ?: break
            val removed = working.removedIndices(best)
            if (removed.none { working.cells[it] == CellState.FLAW }) break
            val cells = working.cells.toMutableList()
            for (index in removed) cells[index] = CellState.EMPTY
            working = StoneGrid(cells, working.size)
            used += 1
        }
        return working.flaws <= 2
    }
}
