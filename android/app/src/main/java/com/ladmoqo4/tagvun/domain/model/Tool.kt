package com.ladmoqo4.tagvun.domain.model

data class Tool(
    val id: String,
    val nameRes: Int,
    val cuts: Int,
    val stressPerCut: Int,
    val inspects: Int,
    val price: Int
)
