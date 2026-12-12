package uz.bakhrom.kubik.ui.game

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit
import androidx.lifecycle.AndroidViewModel
import uz.bakhrom.kubik.game.Game
import uz.bakhrom.kubik.game.GameSave
import uz.bakhrom.kubik.game.GameState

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
/** Qator tozalanganda taxta ustida chiqadigan maqtov. [generation] har safar oshadi. */
data class Praise(val lines: Int, val gained: Int, val allClear: Boolean, val generation: Int)

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("block_blast", Context.MODE_PRIVATE)
    private val game = Game()

    var state by mutableStateOf(loadState())
        private set

    var clearEffect by mutableStateOf(ClearEffect.None)
        private set

    var praise by mutableStateOf<Praise?>(null)
        private set

    var soundOn by mutableStateOf(prefs.getBoolean(KEY_SOUND, true))
        private set

    var vibrationOn by mutableStateOf(prefs.getBoolean(KEY_VIBRATION, true))
        private set

    private val sounds = Sounds(application)

    fun toggleSound() {
        soundOn = !soundOn
        prefs.edit { putBoolean(KEY_SOUND, soundOn) }
    }

    fun toggleVibration() {
        vibrationOn = !vibrationOn
        prefs.edit { putBoolean(KEY_VIBRATION, vibrationOn) }
    }

    override fun onCleared() {
        sounds.release()
    }

    fun place(slot: Int, row: Int, col: Int): Boolean {
        val result = game.place(state, slot, row, col) ?: return false
        state = result.state
        if (result.cleared.isNotEmpty()) {
            clearEffect = ClearEffect(result.cleared, clearEffect.generation + 1)
            praise = Praise(result.lines, result.gained, result.allClear, (praise?.generation ?: 0) + 1)
        }
        if (soundOn) {
            when {
                result.state.isGameOver -> sounds.gameOver()
                result.cleared.isNotEmpty() -> sounds.clear(result.state.combo)
                else -> sounds.place()
            }
        }
        save()
        return true
    }

    fun restart() {
        state = game.newGame(state.bestScore)
        clearEffect = ClearEffect.None
        praise = null
        save()
    }

    /** O'yin ekranidan chiqilganda: qaytib kirganda eski animatsiya qayta o'ynamasin. */
    fun dismissEffects() {
        clearEffect = ClearEffect.None
        praise = null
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
        const val KEY_SOUND = "sound"
        const val KEY_VIBRATION = "vibration"
    }
}
