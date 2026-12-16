package com.ladmoqo4.tagvun.domain.usecase

import com.ladmoqo4.tagvun.domain.repository.ProgressRepository

class UnlockToolUseCase(private val repository: ProgressRepository) {

    operator fun invoke(toolId: String): Boolean {
        val snapshot = repository.snapshot.value
        if (snapshot.unlockedToolIds.contains(toolId)) return false
        val tool = repository.tools().firstOrNull { it.id == toolId } ?: return false
        if (snapshot.dust < tool.price) return false
        return repository.unlockTool(toolId)
    }
}
