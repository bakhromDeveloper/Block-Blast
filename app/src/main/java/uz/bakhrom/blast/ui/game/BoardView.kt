package uz.bakhrom.blast.ui.game

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.dp
import uz.bakhrom.blast.game.BOARD_SIZE
import uz.bakhrom.blast.game.Board
import uz.bakhrom.blast.game.Cell
import uz.bakhrom.blast.game.Lines
import uz.bakhrom.blast.game.Shape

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

    Canvas(
        modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(12.dp))
            .background(BoardBackground)
            .padding(6.dp)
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
        val p = progress.value
        if (p < 1f) {
            clearEffect.cells.forEach { (index, color) ->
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
