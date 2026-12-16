package com.ladmoqo4.tagvun.data.sample

import com.ladmoqo4.tagvun.R
import com.ladmoqo4.tagvun.domain.model.Gem
import com.ladmoqo4.tagvun.domain.model.Tool

object SampleData {

    val tools: List<Tool> = listOf(
        Tool("steel_saw", R.string.tool_steel_saw, 6, 12, 2, 0),
        Tool("garnet_wheel", R.string.tool_garnet_wheel, 7, 10, 3, 1200),
        Tool("corundum_lap", R.string.tool_corundum_lap, 8, 8, 4, 3000),
        Tool("diamond_scaife", R.string.tool_diamond_scaife, 9, 6, 5, 6000)
    )

    val gems: List<Gem> = listOf(
        Gem("quartz", R.string.gem_quartz, 150, 4, 0xFFBFB8D6),
        Gem("amethyst", R.string.gem_amethyst, 300, 5, 0xFF9B7FE8),
        Gem("topaz", R.string.gem_topaz, 450, 5, 0xFFE0A96D),
        Gem("garnet", R.string.gem_garnet, 600, 6, 0xFFC0506A),
        Gem("sapphire", R.string.gem_sapphire, 800, 6, 0xFF5C86E7),
        Gem("emerald", R.string.gem_emerald, 1000, 7, 0xFF5CB88A),
        Gem("ruby", R.string.gem_ruby, 1250, 7, 0xFFE8577A),
        Gem("diamond", R.string.gem_diamond, 1500, 8, 0xFFD8E4F0)
    )

    val defaultToolId: String = tools.first().id
}
