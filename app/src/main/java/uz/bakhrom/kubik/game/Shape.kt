package uz.bakhrom.kubik.game

data class Cell(val row: Int, val col: Int)

data class Shape(val cells: List<Cell>) {
    val width: Int = cells.maxOf { it.col } + 1
    val height: Int = cells.maxOf { it.row } + 1
}

data class Piece(val id: Long, val shape: Shape, val color: Int)

/** Shape from rows of text, where 'X' is a block: shape("XX", "X.") */
fun shape(vararg rows: String): Shape = Shape(
    rows.flatMapIndexed { r, line ->
        line.mapIndexedNotNull { c, ch -> if (ch == 'X') Cell(r, c) else null }
    }
)

object Shapes {
    val ALL: List<Shape> = listOf(
        // Nuqta va chiziqlar
        shape("X"),
        shape("XX"), shape("X", "X"),
        shape("XXX"), shape("X", "X", "X"),
        shape("XXXX"), shape("X", "X", "X", "X"),
        shape("XXXXX"), shape("X", "X", "X", "X", "X"),
        // Kvadrat va to'rtburchaklar
        shape("XX", "XX"),
        shape("XXX", "XXX", "XXX"),
        shape("XXX", "XXX"), shape("XX", "XX", "XX"),
        // Kichik burchaklar
        shape("XX", "X."), shape("XX", ".X"), shape("X.", "XX"), shape(".X", "XX"),
        // Katta burchaklar
        shape("XXX", "X..", "X.."), shape("XXX", "..X", "..X"),
        shape("X..", "X..", "XXX"), shape("..X", "..X", "XXX"),
        // L va J
        shape("X.", "X.", "XX"), shape(".X", ".X", "XX"),
        shape("XX", "X.", "X."), shape("XX", ".X", ".X"),
        shape("XXX", "X.."), shape("XXX", "..X"), shape("X..", "XXX"), shape("..X", "XXX"),
        // T
        shape("XXX", ".X."), shape(".X.", "XXX"), shape("X.", "XX", "X."), shape(".X", "XX", ".X"),
        // S va Z
        shape(".XX", "XX."), shape("XX.", ".XX"), shape("X.", "XX", ".X"), shape(".X", "XX", "X."),
    )
}
