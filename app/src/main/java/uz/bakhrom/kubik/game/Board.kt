package uz.bakhrom.kubik.game

const val BOARD_SIZE = 8
const val EMPTY = -1

data class Lines(val rows: List<Int>, val cols: List<Int>) {
    val count: Int get() = rows.size + cols.size

    fun isEmpty(): Boolean = count == 0

    operator fun contains(cell: Cell): Boolean = cell.row in rows || cell.col in cols
}

/** 8x8 taxta. Har bir katakda rang indeksi yoki [EMPTY]. */
data class Board(val cells: List<Int> = List(BOARD_SIZE * BOARD_SIZE) { EMPTY }) {

    operator fun get(row: Int, col: Int): Int = cells[row * BOARD_SIZE + col]

    fun isEmpty(row: Int, col: Int): Boolean = get(row, col) == EMPTY

    fun canPlace(shape: Shape, row: Int, col: Int): Boolean = shape.cells.all { (r, c) ->
        val rr = row + r
        val cc = col + c
        rr in 0 until BOARD_SIZE && cc in 0 until BOARD_SIZE && isEmpty(rr, cc)
    }

    fun place(shape: Shape, row: Int, col: Int, color: Int): Board {
        require(canPlace(shape, row, col)) { "Shape does not fit at ($row, $col)" }
        val next = cells.toMutableList()
        shape.cells.forEach { (r, c) -> next[(row + r) * BOARD_SIZE + col + c] = color }
        return Board(next)
    }

    fun fullLines(): Lines = Lines(
        rows = (0 until BOARD_SIZE).filter { r -> (0 until BOARD_SIZE).none { c -> isEmpty(r, c) } },
        cols = (0 until BOARD_SIZE).filter { c -> (0 until BOARD_SIZE).none { r -> isEmpty(r, c) } },
    )

    fun clear(lines: Lines): Board = Board(
        cells.mapIndexed { i, color ->
            if (Cell(i / BOARD_SIZE, i % BOARD_SIZE) in lines) EMPTY else color
        }
    )

    fun fitsAnywhere(shape: Shape): Boolean =
        (0..BOARD_SIZE - shape.height).any { r ->
            (0..BOARD_SIZE - shape.width).any { c -> canPlace(shape, r, c) }
        }
}
