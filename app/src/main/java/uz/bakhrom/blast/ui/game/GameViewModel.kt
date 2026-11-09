package uz.bakhrom.blast.ui.game

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit
import androidx.lifecycle.AndroidViewModel
import uz.bakhrom.blast.game.Game
import uz.bakhrom.blast.game.GameSave
import uz.bakhrom.blast.game.GameState

/** Tozalanayotgan kataklar animatsiyasi. [generation] har yangi tozalashda oshadi. */
data class ClearEffect(val cells: Map<Int, Int>, val generation: Int) {
    companion object {
        val None = ClearEffect(emptyMap(), 0)
    }
}

/**
 * O'yin holati har yurishdan keyin saqlanadi — ilova yopilsa yoki tizim uni o'chirib qo'ysa ham
 * o'yin aynan shu joydan davom etadi.
 */
class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("block_blast", Context.MODE_PRIVATE)
    private val game = Game()

    var state by mutableStateOf(loadState())
        private set

    var clearEffect by mutableStateOf(ClearEffect.None)
        private set

    fun place(slot: Int, row: Int, col: Int): Boolean {
        val result = game.place(state, slot, row, col) ?: return false
        state = result.state
        if (result.cleared.isNotEmpty()) {
            clearEffect = ClearEffect(result.cleared, clearEffect.generation + 1)
        }
        save()
        return true
    }

    fun restart() {
        state = game.newGame(state.bestScore)
        clearEffect = ClearEffect.None
        save()
    }

    /** O'yin ekranidan chiqilganda: qaytib kirganda eski animatsiya qayta o'ynamasin. */
    fun dismissEffects() {
        clearEffect = ClearEffect.None
    }

    private fun loadState(): GameState {
        val best = prefs.getInt(KEY_BEST, 0)
        val saved = prefs.getString(KEY_GAME, null)?.let(GameSave::decode)
        return if (saved != null) {
            game.adopt(saved).copy(bestScore = maxOf(best, saved.bestScore))
        } else {
            game.newGame(best)
        }
    }

    private fun save() {
        prefs.edit {
            putString(KEY_GAME, GameSave.encode(state))
            putInt(KEY_BEST, state.bestScore)
        }
    }

    private companion object {
        const val KEY_BEST = "best_score"
        const val KEY_GAME = "game_state"
    }
}
