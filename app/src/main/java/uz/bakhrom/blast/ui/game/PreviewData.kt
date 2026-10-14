package uz.bakhrom.blast.ui.game

import uz.bakhrom.blast.game.BOARD_SIZE
import uz.bakhrom.blast.game.Board
import uz.bakhrom.blast.game.EMPTY
import uz.bakhrom.blast.game.GameState
import uz.bakhrom.blast.game.Piece
import uz.bakhrom.blast.game.shape

/** Preview'lar uchun namuna ma'lumotlar. */
internal object PreviewData {

    /** '.' — bo'sh katak, '0'..'6' — rang indeksi. */
    fun board(vararg rows: String): Board =
        Board(rows.joinToString("").map { if (it == '.') EMPTY else it.digitToInt() })

    val emptyBoard = Board()

    val midGameBoard = board(
        "........",
        "..11....",
        "..1.....",
        "....33..",
        "5...33..",
        "55....6.",
        "5.22..66",
        "0022.4.6",
    )

    /** 0-qator va 0-ustunga bitta blok yetmaydi: (0, 0) ga qo'yilsa ikkalasi tozalanadi. */
    val almostFullLinesBoard = board(
        ".1111222",
        "3.......",
        "3.......",
        "3....55.",
        "4....55.",
        "4.......",
        "4.......",
        "5.......",
    )

    /** Har qator va ustunda bittadan teshik — hech bir katta figura sig'maydi. */
    val gameOverBoard = board(
        "0123456.",
        "1.345601",
        "23456.12",
        "345.0123",
        ".5601234",
        "560123.5",
        "60.23456",
        "0123.560",
    )

    val square = Piece(1, shape("XX", "XX"), 3)
    val lShape = Piece(2, shape("X.", "X.", "XX"), 1)
    val line5 = Piece(3, shape("XXXXX"), 5)
    val single = Piece(4, shape("X"), 2)
    val bigSquare = Piece(5, shape("XXX", "XXX", "XXX"), 6)
    val tShape = Piece(6, shape("XXX", ".X."), 0)

    val newGame = GameState(
        board = emptyBoard,
        tray = listOf(square, lShape, line5),
        bestScore = 1240,
    )

    val midGame = GameState(
        board = midGameBoard,
        tray = listOf(square, null, tShape),
        score = 356,
        bestScore = 1240,
    )

    val combo = midGame.copy(score = 512, combo = 3)

    val lastPiece = GameState(
        board = almostFullLinesBoard,
        tray = listOf(null, null, single),
        score = 780,
        bestScore = 1240,
    )

    val gameOverRecord = GameState(
        board = gameOverBoard,
        tray = listOf(line5, bigSquare, square),
        score = 1380,
        bestScore = 1380,
        isGameOver = true,
    )

    val gameOverNoRecord = gameOverRecord.copy(score = 640, bestScore = 2500)

    /** 0-qator tozalanayotgan payt. */
    val clearingRow: Map<Int, Int> = (0 until BOARD_SIZE).associateWith { it % 7 }

    fun ghost(board: Board, piece: Piece, row: Int, col: Int): Ghost =
        Ghost(piece.shape, row, col, piece.color, board.place(piece.shape, row, col, piece.color).fullLines())
}
