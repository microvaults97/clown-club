package com.ladmoqo4.tagvun.domain.model

object FallbackStone {

    private val ROWS = listOf(
        "............",
        "....####....",
        "..########..",
        ".##########.",
        ".###o####o#.",
        "############",
        "############",
        ".####o#####.",
        ".##########.",
        "..#######...",
        "....####....",
        "............"
    )

    fun grid(): StoneGrid {
        val size = ROWS.size
        val cells = ArrayList<CellState>(size * size)
        for (row in ROWS) {
            for (x in 0 until size) {
                cells.add(
                    when (row.getOrElse(x) { '.' }) {
                        '#' -> CellState.STONE
                        'o' -> CellState.FLAW
                        else -> CellState.EMPTY
                    }
                )
            }
        }
        return StoneGrid(cells, size)
    }
}
