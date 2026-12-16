package com.ladmoqo4.tagvun.data.repository

import com.ladmoqo4.tagvun.data.local.ProgressPreferences
import com.ladmoqo4.tagvun.data.sample.SampleData
import com.ladmoqo4.tagvun.domain.model.GameSettings
import com.ladmoqo4.tagvun.domain.model.Gem
import com.ladmoqo4.tagvun.domain.model.Outcome
import com.ladmoqo4.tagvun.domain.model.ProgressSnapshot
import com.ladmoqo4.tagvun.domain.model.RoundResult
import com.ladmoqo4.tagvun.domain.model.Tool
import com.ladmoqo4.tagvun.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ProgressRepositoryImpl(
    private val preferences: ProgressPreferences
) : ProgressRepository {

    private val state = MutableStateFlow(load())

    override val snapshot: StateFlow<ProgressSnapshot> = state.asStateFlow()

    override fun tools(): List<Tool> = SampleData.tools

    override fun gems(): List<Gem> = SampleData.gems

    override fun activeTool(): Tool {
        val id = state.value.activeToolId
        return SampleData.tools.firstOrNull { it.id == id } ?: SampleData.tools.first()
    }

    override fun nextGem(): Gem {
        val gems = SampleData.gems
        return gems[state.value.gemsCutTotal % gems.size]
    }

    override fun selectTool(id: String) {
        if (!state.value.unlockedToolIds.contains(id)) return
        preferences.writeString(ProgressPreferences.KEY_ACTIVE_TOOL, id)
        state.value = state.value.copy(activeToolId = id)
    }

    override fun unlockTool(id: String): Boolean {
        val current = state.value
        val tool = SampleData.tools.firstOrNull { it.id == id } ?: return false
        if (current.unlockedToolIds.contains(id)) return false
        if (current.dust < tool.price) return false
        val unlocked = current.unlockedToolIds + id
        val dust = current.dust - tool.price
        preferences.writeString(ProgressPreferences.KEY_UNLOCKED_TOOLS, unlocked.joinToString(","))
        preferences.writeInt(ProgressPreferences.KEY_TOTAL_DUST, dust)
        preferences.writeString(ProgressPreferences.KEY_ACTIVE_TOOL, id)
        state.value = current.copy(
            unlockedToolIds = unlocked,
            dust = dust,
            activeToolId = id
        )
        return true
    }

    override fun updateSettings(settings: GameSettings) {
        preferences.writeBoolean(ProgressPreferences.KEY_ASSIST_MARKERS, settings.assistMarkers)
        preferences.writeBoolean(ProgressPreferences.KEY_PLANE_GUIDES, settings.planeGuides)
        preferences.writeBoolean(ProgressPreferences.KEY_CUT_CONFIRM, settings.cutConfirm)
        state.value = state.value.copy(settings = settings)
    }

    override fun commitRound(result: RoundResult) {
        val current = state.value
        val dust = current.dust + result.dust
        val best = maxOf(current.bestScore, result.dust)
        val gemsCut = current.gemsCutTotal + 1
        val collection = current.collection.toMutableMap()
        if (result.outcome != Outcome.SHATTERED && (result.gemAwarded || result.duplicate)) {
            val previous = collection[result.gemId] ?: 0
            collection[result.gemId] = maxOf(previous, result.dust)
        }
        preferences.writeInt(ProgressPreferences.KEY_TOTAL_DUST, dust)
        preferences.writeInt(ProgressPreferences.KEY_BEST_SCORE, best)
        preferences.writeInt(ProgressPreferences.KEY_GEMS_CUT_TOTAL, gemsCut)
        preferences.writeString(ProgressPreferences.KEY_COLLECTION, encode(collection))
        state.value = current.copy(
            dust = dust,
            bestScore = best,
            gemsCutTotal = gemsCut,
            collection = collection
        )
    }

    private fun load(): ProgressSnapshot {
        val unlockedRaw = preferences.readString(
            ProgressPreferences.KEY_UNLOCKED_TOOLS,
            SampleData.defaultToolId
        )
        val unlocked = unlockedRaw.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toMutableSet()
        unlocked.add(SampleData.defaultToolId)
        val activeId = preferences.readString(
            ProgressPreferences.KEY_ACTIVE_TOOL,
            SampleData.defaultToolId
        )
        val active = if (unlocked.contains(activeId)) activeId else SampleData.defaultToolId
        return ProgressSnapshot(
            dust = preferences.readInt(ProgressPreferences.KEY_TOTAL_DUST, 0),
            bestScore = preferences.readInt(ProgressPreferences.KEY_BEST_SCORE, 0),
            gemsCutTotal = preferences.readInt(ProgressPreferences.KEY_GEMS_CUT_TOTAL, 0),
            activeToolId = active,
            unlockedToolIds = unlocked,
            collection = decode(preferences.readString(ProgressPreferences.KEY_COLLECTION, "")),
            settings = GameSettings(
                assistMarkers = preferences.readBoolean(
                    ProgressPreferences.KEY_ASSIST_MARKERS,
                    false
                ),
                planeGuides = preferences.readBoolean(
                    ProgressPreferences.KEY_PLANE_GUIDES,
                    true
                ),
                cutConfirm = preferences.readBoolean(
                    ProgressPreferences.KEY_CUT_CONFIRM,
                    true
                )
            )
        )
    }

    private fun encode(collection: Map<String, Int>): String =
        collection.entries.joinToString(";") { it.key + ":" + it.value }

    private fun decode(raw: String): Map<String, Int> {
        if (raw.isBlank()) return emptyMap()
        val result = LinkedHashMap<String, Int>()
        for (entry in raw.split(";")) {
            val parts = entry.split(":")
            if (parts.size != 2) continue
            val score = parts[1].toIntOrNull() ?: continue
            result[parts[0]] = score
        }
        return result
    }
}
