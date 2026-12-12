package uz.bakhrom.kubik.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Test
import kotlin.random.Random

class GameSaveTest {

    @Test
    fun roundTrip_keepsWholeState() {
        val game = Game(Random(7))
        var state = game.newGame(bestScore = 120)
        state = requireNotNull(game.place(state, 0, 0, 0)).state

        val restored = requireNotNull(GameSave.decode(GameSave.encode(state)))

        assertEquals(state.board, restored.board)
        assertEquals(state.tray.map { it?.shape to it?.color }, restored.tray.map { it?.shape to it?.color })
        assertEquals(state.copy(board = Board(), tray = emptyList()), restored.copy(board = Board(), tray = emptyList()))
    }

    @Test
    fun decode_rejectsBrokenText() {
        assertNull(GameSave.decode(""))
        assertNull(GameSave.decode("v0;1;2;3;4;0;..;-,-,-"))
        assertNull(GameSave.decode("v1;1;2;3;4;0;" + ".".repeat(64) + ";999:1,-,-"))
        assertNull(GameSave.decode("v1;1;2;3;4;0;" + "9".repeat(64) + ";-,-,-"))
    }

    @Test
    fun adopt_givesFreshPieceIds() {
        val game = Game(Random(3))
        val first = game.newGame(0)
        val adopted = game.adopt(requireNotNull(GameSave.decode(GameSave.encode(first))))

        val ids = (first.tray + adopted.tray).mapNotNull { it?.id }
        assertEquals(ids.size, ids.toSet().size)
        assertNotEquals(first.tray.map { it?.id }, adopted.tray.map { it?.id })
    }

    @Test
    fun newRecord_andContinueFlags() {
        val state = GameState(score = 50, bestScore = 50, previousBest = 40)
        assert(state.isNewRecord && state.canContinue)
        assert(!state.copy(isGameOver = true).canContinue)
        assert(!GameState().canContinue)
    }
}
