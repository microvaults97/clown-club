package com.ladmoqo4.tagvun.presentation.app

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ladmoqo4.tagvun.core.di.AppViewModelFactory
import com.ladmoqo4.tagvun.core.navigation.Screen
import com.ladmoqo4.tagvun.core.theme.BgDeep
import com.ladmoqo4.tagvun.presentation.collection.CollectionRoute
import com.ladmoqo4.tagvun.presentation.game.GameRoute
import com.ladmoqo4.tagvun.presentation.gameover.GameOverRoute
import com.ladmoqo4.tagvun.presentation.menu.MenuRoute
import com.ladmoqo4.tagvun.presentation.splash.SplashRoute
import com.ladmoqo4.tagvun.presentation.workshop.WorkshopRoute

@Composable
fun AppRoot() {
    val appViewModel: AppViewModel = viewModel(factory = AppViewModelFactory.factory)
    val screen by appViewModel.screen.collectAsStateWithLifecycle()

    BackHandler(enabled = screen !is Screen.Splash && screen !is Screen.Menu) {
        appViewModel.back()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDeep)
    ) {
        AnimatedContent(
            targetState = screen,
            transitionSpec = { fadeIn(tween(380)) togetherWith fadeOut(tween(380)) },
            label = "screen"
        ) { target ->
            when (target) {
                is Screen.Splash -> SplashRoute(
                    onFinished = appViewModel::onSplashFinished
                )

                is Screen.Menu -> MenuRoute(
                    onPlay = appViewModel::newRound,
                    onWorkshop = { appViewModel.open(Screen.Workshop) },
                    onCollection = { appViewModel.open(Screen.Collection) }
                )

                is Screen.Game -> GameRoute(
                    roundId = target.roundId,
                    onGameOver = appViewModel::finishRound,
                    onMenu = appViewModel::toMenu
                )

                is Screen.GameOver -> GameOverRoute(
                    result = target.result,
                    onPlayAgain = appViewModel::newRound,
                    onMenu = appViewModel::toMenu,
                    onCollection = { appViewModel.open(Screen.Collection) }
                )

                is Screen.Workshop -> WorkshopRoute(
                    onMenu = appViewModel::toMenu
                )

                is Screen.Collection -> CollectionRoute(
                    onMenu = appViewModel::toMenu
                )
            }
        }
    }
}
