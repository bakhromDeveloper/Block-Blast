package uz.bakhrom.kubik.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class GameTest {
    private val line4 = shape("XXXX")
    private val single = shape("X")

    @Test
    fun canPlace_respectsBoundsAndOccupiedCells() {
        val board = Board().place(single, 0, 0, color = 1)

        assertTrue(board.canPlace(line4, 1, 4))
        assertFalse(board.canPlace(line4, 1, 5)) // chetdan chiqadi
        assertFalse(board.canPlace(line4, 0, 0)) // band katak
        assertFalse(board.canPlace(single, -1, 0))
    }

    @Test
    fun fullLines_findsRowsAndColumns() {
        var board = Board()
        board = board.place(line4, 0, 0, 0).place(line4, 0, 4, 0)
        board = board.place(shape("X", "X", "X", "X"), 1, 7, 0).place(shape("X", "X", "X"), 5, 7, 0)

        assertEquals(Lines(rows = listOf(0), cols = listOf(7)), board.fullLines())
        val cleared = board.clear(board.fullLines())
        assertTrue((0 until BOARD_SIZE).all { cleared.isEmpty(0, it) && cleared.isEmpty(it, 7) })
    }

    @Test
    fun fitsAnywhere_falseWhenBoardFull() {
        val full = Board(List(BOARD_SIZE * BOARD_SIZE) { 0 })
        assertFalse(full.fitsAnywhere(single))
        assertTrue(Board().fitsAnywhere(shape("XXXXX")))
    }

    @Test
    fun place_clearsLineAndScores() {
        val game = Game(Random(42))
        val board = Board().place(line4, 0, 0, 0).place(shape("XXX"), 0, 4, 0)
        val state = GameState(
            board = board,
            tray = listOf(Piece(100, single, 2), Piece(101, single, 3), null),
        )

        val result = requireNotNull(game.place(state, slot = 0, row = 0, col = 7))

        assertTrue((0 until BOARD_SIZE).all { result.state.board.isEmpty(0, it) })
        // Taxtada faqat shu qator bor edi: qator ochkosi ustiga "taxta toza" bonusi qo'shiladi
        assertTrue(result.allClear)
        assertEquals(1, result.lines)
        assertEquals(1 + 10 + ALL_CLEAR_BONUS, result.gained)
        assertEquals(1, result.state.combo)
        assertEquals(BOARD_SIZE, result.cleared.size)
        assertNull(result.state.tray[0])
    }

    @Test
    fun place_refillsTrayWhenEmpty() {
        val game = Game(Random(1))
        val state = GameState(tray = listOf(Piece(1, single, 0), null, null))

        val result = requireNotNull(game.place(state, 0, 3, 3))

        assertEquals(TRAY_SIZE, result.state.tray.filterNotNull().size)
    }

    @Test
    fun place_rejectsInvalidMove() {
        val game = Game(Random(1))
        val state = GameState(tray = listOf(Piece(1, line4, 0), null, null))

        assertNull(game.place(state, 0, 0, 6))
        assertNull(game.place(state, 1, 0, 0)) // bo'sh slot
    }
}
