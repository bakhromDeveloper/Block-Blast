package uz.bakhrom.kubik.game

/**
 * O'yin holatini qisqa matnga aylantiradi (SharedPreferences'da saqlash uchun).
 *
 * Format: `v1;score;best;previousBest;combo;over;board;tray`
 * - board — 64 belgi: '.' bo'sh, '0'..'6' rang
 * - tray — vergul bilan: `shapeIndex:color` yoki `-` (ishlatilgan slot)
 */
object GameSave {
    private const val VERSION = "v1"

    fun encode(state: GameState): String = listOf(
        VERSION,
        state.score,
        state.bestScore,
        state.previousBest,
        state.combo,
        if (state.isGameOver) 1 else 0,
        state.board.cells.joinToString("") { if (it == EMPTY) "." else it.toString() },
        state.tray.joinToString(",") { piece ->
            piece?.let { "${Shapes.ALL.indexOf(it.shape)}:${it.color}" } ?: "-"
        },
    ).joinToString(";")

    /** Buzilgan yoki eski formatdagi matn uchun null qaytaradi. */
    fun decode(text: String): GameState? = runCatching {
        val parts = text.split(";")
        require(parts.size == 8 && parts[0] == VERSION)

        val cells = parts[6].map { ch -> if (ch == '.') EMPTY else ch.digitToInt().also { require(it < COLOR_COUNT) } }
        require(cells.size == BOARD_SIZE * BOARD_SIZE)

        val tray = parts[7].split(",").mapIndexed { i, item ->
            if (item == "-") return@mapIndexed null
            val (shape, color) = item.split(":").map(String::toInt)
            require(color in 0 until COLOR_COUNT)
            Piece(id = i.toLong(), shape = Shapes.ALL[shape], color = color)
        }
        require(tray.size == TRAY_SIZE)

        GameState(
            board = Board(cells),
            tray = tray,
            score = parts[1].toInt(),
            bestScore = parts[2].toInt(),
            previousBest = parts[3].toInt(),
            combo = parts[4].toInt(),
            isGameOver = parts[5] == "1",
        )
    }.getOrNull()
}
