package com.ladmoqo4.tagvun.domain.model

data class CutPreview(
    val cellsRemoved: Int,
    val flawsRemoved: Int,
    val stressDelta: Int,
    val countsAsFacet: Boolean
) {
    companion object {
        val NONE = CutPreview(0, 0, 0, false)
    }
}
