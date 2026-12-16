package com.ladmoqo4.tagvun.core.di

import android.content.Context
import com.ladmoqo4.tagvun.data.local.ProgressPreferences
import com.ladmoqo4.tagvun.data.repository.ProgressRepositoryImpl
import com.ladmoqo4.tagvun.domain.repository.ProgressRepository
import com.ladmoqo4.tagvun.domain.usecase.ApplyCutUseCase
import com.ladmoqo4.tagvun.domain.usecase.AppraiseRoundUseCase
import com.ladmoqo4.tagvun.domain.usecase.CandidatePlanesUseCase
import com.ladmoqo4.tagvun.domain.usecase.GenerateStoneUseCase
import com.ladmoqo4.tagvun.domain.usecase.PreviewCutUseCase
import com.ladmoqo4.tagvun.domain.usecase.RotateStoneUseCase
import com.ladmoqo4.tagvun.domain.usecase.UnlockToolUseCase

object ServiceLocator {

    private var repository: ProgressRepository? = null

    val candidatePlanes = CandidatePlanesUseCase()
    val generateStone = GenerateStoneUseCase(candidatePlanes)
    val rotateStone = RotateStoneUseCase()
    val previewCut = PreviewCutUseCase()
    val applyCut = ApplyCutUseCase()
    val appraiseRound = AppraiseRoundUseCase()

    fun init(context: Context) {
        if (repository == null) {
            repository = ProgressRepositoryImpl(ProgressPreferences(context.applicationContext))
        }
    }

    fun progress(): ProgressRepository =
        repository ?: throw IllegalStateException("ServiceLocator.init was not called")

    fun unlockTool(): UnlockToolUseCase = UnlockToolUseCase(progress())
}
