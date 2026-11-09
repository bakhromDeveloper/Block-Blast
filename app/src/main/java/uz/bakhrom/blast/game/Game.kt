package uz.bakhrom.blast.game

import kotlin.random.Random

const val TRAY_SIZE = 3
const val COLOR_COUNT = 7

data class GameState(
    val board: Board = Board(),
    val tray: List<Piece?> = List(TRAY_SIZE) { null },
    val score: Int = 0,
    val bestScore: Int = 0,
    val combo: Int = 0,
    val isGameOver: Boolean = false,
    /** Shu o'yin boshlanishidagi rekord — "Yangi rekord!" ni aniqlash uchun. */
    val previousBest: Int = 0,
) {
    val isNewRecord: Boolean get() = score > previousBest

    /** O'yin boshlangan va hali tugamagan — davom ettirsa bo'ladi. */
    val canContinue: Boolean get() = !isGameOver && score > 0
}

data class MoveResult(
    val state: GameState,
    /** Tozalangan kataklar: indeks -> rang (animatsiya uchun). */
    val cleared: Map<Int, Int>,
    val gained: Int,
)

object Scoring {
    /** Har bir blok uchun 1 ochko, tozalangan qatorlar uchun 10 * n² * combo. */
    fun points(cellsPlaced: Int, linesCleared: Int, combo: Int): Int {
        if (linesCleared == 0) return cellsPlaced
        return cellsPlaced + 10 * linesCleared * linesCleared * combo
    }
}

class Game(private val random: Random = Random.Default) {
    private var nextId = 0L

    fun newGame(bestScore: Int): GameState {
        val board = Board()
        return GameState(board = board, tray = newTray(board), bestScore = bestScore, previousBest = bestScore)
    }

    /** Saqlangan holatni qabul qiladi: figuralarga shu o'yin ichida yagona id beriladi. */
    fun adopt(saved: GameState): GameState = saved.copy(tray = saved.tray.map { it?.copy(id = nextId++) })

    /** Figurani qo'yadi. Qo'yib bo'lmasa null qaytaradi. */
    fun place(state: GameState, slot: Int, row: Int, col: Int): MoveResult? {
        val piece = state.tray.getOrNull(slot) ?: return null
        if (state.isGameOver || !state.board.canPlace(piece.shape, row, col)) return null

        val placed = state.board.place(piece.shape, row, col, piece.color)
        val lines = placed.fullLines()
        val combo = if (lines.isEmpty()) 0 else state.combo + 1
        val gained = Scoring.points(piece.shape.cells.size, lines.count, combo)
        val board = placed.clear(lines)

        var tray = state.tray.toMutableList<Piece?>().also { it[slot] = null }.toList()
        if (tray.all { it == null }) tray = newTray(board)

        val score = state.score + gained
        val next = state.copy(
            board = board,
            tray = tray,
            score = score,
            bestScore = maxOf(state.bestScore, score),
            combo = combo,
            isGameOver = tray.filterNotNull().none { board.fitsAnywhere(it.shape) },
        )
        val cleared = placed.cells.withIndex()
            .filter { (i, _) -> Cell(i / BOARD_SIZE, i % BOARD_SIZE) in lines }
            .associate { (i, color) -> i to color }
        return MoveResult(next, cleared, gained)
    }

    /** 3 ta tasodifiy figura; iloji bo'lsa kamida bittasi taxtaga sig'adi. */
    private fun newTray(board: Board): List<Piece?> {
        var shapes = List(TRAY_SIZE) { Shapes.ALL.random(random) }
        var attempts = 0
        while (shapes.none { board.fitsAnywhere(it) } && attempts++ < 20) {
            shapes = List(TRAY_SIZE) { Shapes.ALL.random(random) }
        }
        return shapes.map { Piece(nextId++, it, random.nextInt(COLOR_COUNT)) }
    }
}
