package com.ladmoqo4.tagvun.core.di

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.ladmoqo4.tagvun.presentation.app.AppViewModel
import com.ladmoqo4.tagvun.presentation.collection.CollectionViewModel
import com.ladmoqo4.tagvun.presentation.game.GameViewModel
import com.ladmoqo4.tagvun.presentation.gameover.GameOverViewModel
import com.ladmoqo4.tagvun.presentation.menu.MenuViewModel
import com.ladmoqo4.tagvun.presentation.splash.SplashViewModel
import com.ladmoqo4.tagvun.presentation.workshop.WorkshopViewModel

object AppViewModelFactory {

    val factory: ViewModelProvider.Factory = viewModelFactory {
        initializer { AppViewModel() }
        initializer { SplashViewModel() }
        initializer { MenuViewModel(ServiceLocator.progress()) }
        initializer {
            GameViewModel(
                repository = ServiceLocator.progress(),
                generateStone = ServiceLocator.generateStone,
                candidatePlanes = ServiceLocator.candidatePlanes,
                rotateStone = ServiceLocator.rotateStone,
                previewCut = ServiceLocator.previewCut,
                applyCut = ServiceLocator.applyCut,
                appraiseRound = ServiceLocator.appraiseRound
            )
        }
        initializer { GameOverViewModel(ServiceLocator.progress()) }
        initializer { WorkshopViewModel(ServiceLocator.progress(), ServiceLocator.unlockTool()) }
        initializer { CollectionViewModel(ServiceLocator.progress()) }
    }
}
