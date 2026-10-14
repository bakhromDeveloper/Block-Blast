package uz.bakhrom.blast.ui.game

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit
import androidx.lifecycle.AndroidViewModel
import uz.bakhrom.blast.game.Game
import uz.bakhrom.blast.game.GameState

/** Tozalanayotgan kataklar animatsiyasi. [generation] har yangi tozalashda oshadi. */
data class ClearEffect(val cells: Map<Int, Int>, val generation: Int) {
    companion object {
        val None = ClearEffect(emptyMap(), 0)
    }
}

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("block_blast", Context.MODE_PRIVATE)
    private val game = Game()

    var state by mutableStateOf(game.newGame(prefs.getInt(KEY_BEST, 0)))
        private set

    var clearEffect by mutableStateOf(ClearEffect.None)
        private set

    fun place(slot: Int, row: Int, col: Int): Boolean {
        val result = game.place(state, slot, row, col) ?: return false
        state = result.state
        if (result.cleared.isNotEmpty()) {
            clearEffect = ClearEffect(result.cleared, clearEffect.generation + 1)
        }
        if (state.bestScore > prefs.getInt(KEY_BEST, 0)) {
            prefs.edit { putInt(KEY_BEST, state.bestScore) }
        }
        return true
    }

    fun restart() {
        state = game.newGame(state.bestScore)
        clearEffect = ClearEffect.None
    }

    private companion object {
        const val KEY_BEST = "best_score"
    }
}
