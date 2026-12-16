package com.ladmoqo4.tagvun.domain.repository

import com.ladmoqo4.tagvun.domain.model.Gem
import com.ladmoqo4.tagvun.domain.model.GameSettings
import com.ladmoqo4.tagvun.domain.model.ProgressSnapshot
import com.ladmoqo4.tagvun.domain.model.RoundResult
import com.ladmoqo4.tagvun.domain.model.Tool
import kotlinx.coroutines.flow.StateFlow

interface ProgressRepository {

    val snapshot: StateFlow<ProgressSnapshot>

    fun tools(): List<Tool>

    fun gems(): List<Gem>

    fun activeTool(): Tool

    fun nextGem(): Gem

    fun selectTool(id: String)

    fun unlockTool(id: String): Boolean

    fun updateSettings(settings: GameSettings)

    fun commitRound(result: RoundResult)
}
