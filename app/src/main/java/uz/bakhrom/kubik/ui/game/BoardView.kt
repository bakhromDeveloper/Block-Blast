package uz.bakhrom.kubik.ui.game

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import uz.bakhrom.kubik.game.BOARD_SIZE
import uz.bakhrom.kubik.game.Board
import uz.bakhrom.kubik.game.Cell
import uz.bakhrom.kubik.game.Lines
import uz.bakhrom.kubik.game.Shape

internal val BoardPadding = 6.dp

/** Sudralayotgan figura taxtaning qayeriga tushishi va qaysi qatorlarni tozalashi. */
data class Ghost(val shape: Shape, val row: Int, val col: Int, val color: Int, val lines: Lines)

@Composable
fun BoardView(
    board: Board,
    ghost: Ghost?,
    clearEffect: ClearEffect,
    onPositioned: (LayoutCoordinates) -> Unit,
    modifier: Modifier = Modifier,
) {
    val progress = remember { Animatable(1f) }
    LaunchedEffect(clearEffect.generation) {
        if (clearEffect.cells.isNotEmpty()) {
            progress.snapTo(0f)
            progress.animateTo(1f, tween(durationMillis = 400))
        }
    }

    BoardGrid(
        board = board,
        ghost = ghost,
        clearingCells = clearEffect.cells,
        clearProgress = progress.value,
        onPositioned = onPositioned,
        modifier = modifier,
    )
}

/** Taxtaning o'zi. [clearProgress] 0..1 — tozalanayotgan bloklar animatsiyasi holati. */
@Composable
fun BoardGrid(
    board: Board,
    ghost: Ghost?,
    clearingCells: Map<Int, Int>,
    clearProgress: Float,
    modifier: Modifier = Modifier,
    onPositioned: (LayoutCoordinates) -> Unit = {},
) {
    Canvas(
        modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(12.dp))
            .background(BoardBackground)
            .padding(BoardPadding)
            .onGloballyPositioned(onPositioned)
    ) {
        val cell = size.width / BOARD_SIZE
        val gap = cell * 0.04f
        val inner = cell - gap * 2
        val ghostCells = ghost?.shape?.cells
            ?.map { Cell(ghost.row + it.row, ghost.col + it.col) }
            ?.toSet()
            .orEmpty()

        for (r in 0 until BOARD_SIZE) {
            for (c in 0 until BOARD_SIZE) {
                val topLeft = Offset(c * cell + gap, r * cell + gap)
                val color = board[r, c]
                val pos = Cell(r, c)
                when {
                    // Tozalanadigan qatorlar figura rangida yonadi
                    ghost != null && pos in ghost.lines ->
                        drawBlock(BlockColors[ghost.color], topLeft, inner)
                    color >= 0 -> drawBlock(BlockColors[color], topLeft, inner)
                    pos in ghostCells -> {
                        drawEmptyCell(topLeft, inner)
                        drawBlock(BlockColors[ghost!!.color], topLeft, inner, alpha = 0.4f)
                    }
                    else -> drawEmptyCell(topLeft, inner)
                }
            }
        }

        // Tozalanayotgan bloklar kichrayib yo'qoladi
        val p = clearProgress
        if (p < 1f) {
            clearingCells.forEach { (index, color) ->
                val r = index / BOARD_SIZE
                val c = index % BOARD_SIZE
                val shrink = inner * p / 2
                drawBlock(
                    BlockColors[color],
                    Offset(c * cell + gap + shrink, r * cell + gap + shrink),
                    inner - shrink * 2,
                    alpha = 1f - p,
                )
            }
        }
    }
}

private const val PREVIEW_GROUP = "Board"

@Composable
private fun BoardPreview(
    board: Board,
    ghost: Ghost? = null,
    clearingCells: Map<Int, Int> = emptyMap(),
    clearProgress: Float = 1f,
) {
    BoardGrid(
        board = board,
        ghost = ghost,
        clearingCells = clearingCells,
        clearProgress = clearProgress,
        modifier = Modifier
            .padding(16.dp)
            .width(360.dp),
    )
}

@Preview(name = "Bo'sh", group = PREVIEW_GROUP, showBackground = true, backgroundColor = 0xFF4A6FC4)
@Composable
private fun BoardEmptyPreview() {
    BoardPreview(PreviewData.emptyBoard)
}

@Preview(name = "O'yin o'rtasi", group = PREVIEW_GROUP, showBackground = true, backgroundColor = 0xFF4A6FC4)
@Composable
private fun BoardMidGamePreview() {
    BoardPreview(PreviewData.midGameBoard)
}

@Preview(name = "Soya — joy bor", group = PREVIEW_GROUP, showBackground = true, backgroundColor = 0xFF4A6FC4)
@Composable
private fun BoardGhostPreview() {
    val board = PreviewData.midGameBoard
    BoardPreview(board, ghost = PreviewData.ghost(board, PreviewData.square, row = 1, col = 5))
}

@Preview(name = "Soya — qator va ustun tozalanadi", group = PREVIEW_GROUP, showBackground = true, backgroundColor = 0xFF4A6FC4)
@Composable
private fun BoardGhostClearsLinesPreview() {
    val board = PreviewData.almostFullLinesBoard
    BoardPreview(board, ghost = PreviewData.ghost(board, PreviewData.single, row = 0, col = 0))
}

@Preview(name = "Tozalanish — boshlanishi", group = PREVIEW_GROUP, showBackground = true, backgroundColor = 0xFF4A6FC4)
@Composable
private fun BoardClearingStartPreview() {
    BoardPreview(PreviewData.midGameBoard, clearingCells = PreviewData.clearingRow, clearProgress = 0.2f)
}

@Preview(name = "Tozalanish — oxiri", group = PREVIEW_GROUP, showBackground = true, backgroundColor = 0xFF4A6FC4)
@Composable
private fun BoardClearingEndPreview() {
    BoardPreview(PreviewData.midGameBoard, clearingCells = PreviewData.clearingRow, clearProgress = 0.7f)
}

@Preview(name = "Joy qolmagan", group = PREVIEW_GROUP, showBackground = true, backgroundColor = 0xFF4A6FC4)
@Composable
private fun BoardGameOverPreview() {
    BoardPreview(PreviewData.gameOverBoard)
}

@Preview(name = "Kichik ekran", group = PREVIEW_GROUP, showBackground = true, backgroundColor = 0xFF4A6FC4, widthDp = 240)
@Composable
private fun BoardSmallPreview() {
    BoardGrid(
        board = PreviewData.midGameBoard,
        ghost = null,
        clearingCells = emptyMap(),
        clearProgress = 1f,
        modifier = Modifier
            .padding(8.dp)
            .fillMaxWidth(),
    )
}

/** Interaktiv rejimda (Start Interactive Mode) tozalanish animatsiyasi o'ynaydi. */
@Preview(name = "Animatsiya bilan", group = PREVIEW_GROUP, showBackground = true, backgroundColor = 0xFF4A6FC4)
@Composable
private fun BoardViewAnimatedPreview() {
    BoardView(
        board = PreviewData.midGameBoard,
        ghost = null,
        clearEffect = ClearEffect(PreviewData.clearingRow, generation = 1),
        onPositioned = {},
        modifier = Modifier
            .padding(16.dp)
            .width(360.dp),
    )
}
