package com.ladmoqo4.tagvun.presentation.app

import androidx.lifecycle.ViewModel
import com.ladmoqo4.tagvun.core.navigation.Screen
import com.ladmoqo4.tagvun.domain.model.RoundResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppViewModel : ViewModel() {

    private val _screen = MutableStateFlow<Screen>(Screen.Splash)
    val screen: StateFlow<Screen> = _screen.asStateFlow()

    private val backStack = ArrayList<Screen>()
    private var roundCounter = 0L

    fun onSplashFinished() {
        backStack.clear()
        _screen.value = Screen.Menu
    }

    fun open(destination: Screen) {
        backStack.add(_screen.value)
        _screen.value = destination
    }

    fun newRound() {
        roundCounter += 1
        backStack.clear()
        backStack.add(Screen.Menu)
        _screen.value = Screen.Game(roundCounter)
    }

    fun finishRound(result: RoundResult) {
        _screen.value = Screen.GameOver(result)
    }

    fun toMenu() {
        backStack.clear()
        _screen.value = Screen.Menu
    }

    fun back() {
        val previous = backStack.removeLastOrNull() ?: return
        _screen.value = previous
    }
}
