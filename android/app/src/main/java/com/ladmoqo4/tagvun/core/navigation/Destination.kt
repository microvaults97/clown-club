package com.ladmoqo4.tagvun.core.navigation

import com.ladmoqo4.tagvun.domain.model.RoundResult

sealed interface Screen {

    data object Splash : Screen

    data object Menu : Screen

    data class Game(val roundId: Long) : Screen

    data class GameOver(val result: RoundResult) : Screen

    data object Workshop : Screen

    data object Collection : Screen
}
