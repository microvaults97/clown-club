package com.ladmoqo4.tagvun.domain.model

data class CutPlane(val angleDeg: Int, val offset: Int, val discardAbove: Boolean) {

    fun value(x: Int, y: Int): Int = planeValue(angleDeg, x, y)

    fun removes(x: Int, y: Int): Boolean {
        val v = value(x, y)
        return if (discardAbove) v >= offset else v <= offset
    }

    companion object {
        val ANGLES = listOf(0, 45, 90, 135)

        fun planeValue(angleDeg: Int, x: Int, y: Int): Int = when (angleDeg) {
            0 -> y
            45 -> x + y
            90 -> x
            else -> x - y
        }
    }
}

fun StoneGrid.removedIndices(plane: CutPlane): Set<Int> {
    val result = HashSet<Int>()
    for (y in 0 until size) {
        for (x in 0 until size) {
            if (at(x, y) != CellState.EMPTY && plane.removes(x, y)) result.add(y * size + x)
        }
    }
    return result
}
