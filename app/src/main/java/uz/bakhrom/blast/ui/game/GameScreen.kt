package uz.bakhrom.blast.ui.game

import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import uz.bakhrom.blast.R
import uz.bakhrom.blast.game.BOARD_SIZE
import uz.bakhrom.blast.game.Piece
import kotlin.math.min
import kotlin.math.roundToInt

private const val TRAY_GRID = 5 // eng katta figura 5 katak

@Composable
fun GameScreen(vm: GameViewModel = viewModel()) {
    val state = vm.state
    val lift = with(LocalDensity.current) { 56.dp.toPx() }

    var boardOrigin by remember { mutableStateOf(Offset.Zero) }
    var boardCell by remember { mutableFloatStateOf(0f) }
    var dragSlot by remember { mutableIntStateOf(-1) }
    var pointer by remember { mutableStateOf(Offset.Zero) }

    val dragPiece = state.tray.getOrNull(dragSlot)

    // Figura barmoqdan biroz yuqorida, taxta katagi o'lchamida ko'rinadi
    fun pieceTopLeft(piece: Piece): Offset = pointer - Offset(
        piece.shape.width * boardCell / 2,
        piece.shape.height * boardCell + lift,
    )

    fun dropTarget(piece: Piece): Pair<Int, Int>? {
        if (boardCell <= 0f) return null
        val rel = pieceTopLeft(piece) - boardOrigin
        val row = (rel.y / boardCell).roundToInt()
        val col = (rel.x / boardCell).roundToInt()
        return if (vm.state.board.canPlace(piece.shape, row, col)) row to col else null
    }

    val ghost = dragPiece?.let { piece ->
        dropTarget(piece)?.let { (row, col) ->
            val lines = state.board.place(piece.shape, row, col, piece.color).fullLines()
            Ghost(piece.shape, row, col, piece.color, lines)
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(BackgroundTop, BackgroundBottom)))
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Header(score = state.score, best = state.bestScore, combo = state.combo)
            Spacer(Modifier.height(16.dp))
            BoardView(
                board = state.board,
                ghost = ghost,
                clearEffect = vm.clearEffect,
                onPositioned = {
                    boardOrigin = it.positionInRoot()
                    boardCell = it.size.width.toFloat() / BOARD_SIZE
                },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.weight(1f))
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                state.tray.forEachIndexed { slot, piece ->
                    TraySlot(
                        piece = piece,
                        hidden = slot == dragSlot,
                        fits = piece != null && state.board.fitsAnywhere(piece.shape),
                        onDragStart = { position ->
                            if (!state.isGameOver) {
                                dragSlot = slot
                                pointer = position
                            }
                        },
                        onDrag = { delta -> pointer += delta },
                        onDragEnd = { completed ->
                            val piece = vm.state.tray.getOrNull(dragSlot)
                            val target = piece?.let(::dropTarget)
                            if (completed && target != null) vm.place(dragSlot, target.first, target.second)
                            dragSlot = -1
                        },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                }
            }
            Spacer(Modifier.weight(1f))
        }

        // Sudralayotgan figura
        if (dragPiece != null && boardCell > 0f) {
            Canvas(Modifier.fillMaxSize()) {
                drawShape(dragPiece.shape, BlockColors[dragPiece.color], pieceTopLeft(dragPiece), boardCell)
            }
        }

        if (state.isGameOver) {
            GameOverOverlay(score = state.score, best = state.bestScore, onRestart = vm::restart)
        }
    }
}

@Composable
private fun Header(score: Int, best: Int, combo: Int) {
    val animatedScore by animateIntAsState(score, label = "score")
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "👑 $best",
            color = Color(0xFFFFD54F),
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = animatedScore.toString(),
            color = Color.White,
            fontSize = 48.sp,
            fontWeight = FontWeight.ExtraBold,
        )
        Box(Modifier.height(28.dp)) {
            androidx.compose.animation.AnimatedVisibility(visible = combo >= 2, enter = scaleIn() + fadeIn(), exit = fadeOut()) {
                Text(
                    text = stringResource(R.string.combo, combo),
                    color = Color(0xFFFFEB3B),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun TraySlot(
    piece: Piece?,
    hidden: Boolean,
    fits: Boolean,
    onDragStart: (Offset) -> Unit,
    onDrag: (Offset) -> Unit,
    onDragEnd: (completed: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    var origin by remember { mutableStateOf(Offset.Zero) }
    val currentOnDragStart by rememberUpdatedState(onDragStart)
    val currentOnDrag by rememberUpdatedState(onDrag)
    val currentOnDragEnd by rememberUpdatedState(onDragEnd)

    Box(
        modifier
            .onGloballyPositioned { origin = it.positionInRoot() }
            .pointerInput(piece?.id) {
                if (piece == null) return@pointerInput
                awaitEachGesture {
                    val down = awaitFirstDown()
                    down.consume()
                    currentOnDragStart(origin + down.position)
                    val completed = drag(down.id) { change ->
                        currentOnDrag(change.positionChange())
                        change.consume()
                    }
                    currentOnDragEnd(completed)
                }
            }
    ) {
        if (piece != null && !hidden) {
            Canvas(Modifier.fillMaxSize()) {
                val cell = min(size.width, size.height) / TRAY_GRID
                val topLeft = Offset(
                    (size.width - piece.shape.width * cell) / 2,
                    (size.height - piece.shape.height * cell) / 2,
                )
                drawShape(piece.shape, BlockColors[piece.color], topLeft, cell, alpha = if (fits) 1f else 0.35f)
            }
        }
    }
}

@Composable
private fun GameOverOverlay(score: Int, best: Int, onRestart: () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.65f))
            .pointerInput(Unit) { awaitEachGesture { awaitFirstDown().consume() } },
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = stringResource(R.string.game_over),
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
            )
            Spacer(Modifier.height(16.dp))
            Text(text = score.toString(), color = Color.White, fontSize = 56.sp, fontWeight = FontWeight.ExtraBold)
            Text(
                text = stringResource(R.string.best_score, best),
                color = Color(0xFFFFD54F),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(32.dp))
            Button(
                onClick = onRestart,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF43A047)),
            ) {
                Text(
                    text = stringResource(R.string.play_again),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp),
                )
            }
        }
    }
}
