package uz.bakhrom.blast.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import uz.bakhrom.blast.ui.game.GameScreen
import uz.bakhrom.blast.ui.game.GameViewModel
import uz.bakhrom.blast.ui.home.HomeScreen

private enum class Screen { Home, Game }

@Composable
fun KubikApp(vm: GameViewModel = viewModel()) {
    var screen by rememberSaveable { mutableStateOf(Screen.Home) }

    AnimatedContent(
        targetState = screen,
        transitionSpec = { fadeIn(tween(250)) togetherWith fadeOut(tween(250)) },
        label = "screen",
    ) { current ->
        when (current) {
            Screen.Home -> HomeScreen(
                best = vm.state.bestScore,
                canContinue = vm.state.canContinue,
                onContinue = { screen = Screen.Game },
                onNewGame = {
                    vm.restart()
                    screen = Screen.Game
                },
            )
            Screen.Game -> GameScreen(
                vm = vm,
                onHome = {
                    vm.dismissEffects()
                    screen = Screen.Home
                },
            )
        }
    }
}
