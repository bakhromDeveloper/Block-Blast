package uz.bakhrom.blast.ui.game

import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import uz.bakhrom.blast.ui.common.ButtonBlue
import uz.bakhrom.blast.ui.common.ChunkyButton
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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.structuralEqualityPolicy
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import uz.bakhrom.blast.R
import uz.bakhrom.blast.game.BOARD_SIZE
import uz.bakhrom.blast.game.GameState
import uz.bakhrom.blast.game.Piece
import uz.bakhrom.blast.ui.theme.KubikTheme
import kotlin.math.min
import kotlin.math.roundToInt

private const val TRAY_GRID = 5 // eng katta figura 5 katak
internal val ScreenPadding = 16.dp
internal val TrayHeight = 140.dp
private val MaxContentWidth = 560.dp // planshet va katta ekranlarda o'yin markazda qoladi
internal val DragLift = 56.dp // figura barmoqdan shuncha yuqorida turadi

/** Sudrash holati. [pointer] taxtaning chap-yuqori burchagiga nisbatan (px). */
@Stable
class DragState(slot: Int = -1, pointer: Offset = Offset.Zero) {
    var slot by mutableIntStateOf(slot)
    var pointer by mutableStateOf(pointer)
}

@Composable
fun GameScreen(onHome: () -> Unit, vm: GameViewModel = viewModel()) {
    BackHandler(onBack = onHome)
    GameContent(
        state = vm.state,
        clearEffect = vm.clearEffect,
        onPlace = { slot, row, col -> vm.place(slot, row, col) },
        onRestart = vm::restart,
        onHome = onHome,
    )
}

@Composable
fun GameContent(
    state: GameState,
    clearEffect: ClearEffect,
    onPlace: (slot: Int, row: Int, col: Int) -> Unit,
    onRestart: () -> Unit,
    onHome: () -> Unit = {},
    drag: DragState = remember { DragState() },
) {
    val lift = with(LocalDensity.current) { DragLift.toPx() }
    val haptics = LocalHapticFeedback.current

    // Qatorlar tozalanganda kuchliroq tebranish
    LaunchedEffect(clearEffect.generation) {
        if (clearEffect.cells.isNotEmpty()) haptics.performHapticFeedback(HapticFeedbackType.Confirm)
    }

    var boardOrigin by remember { mutableStateOf(Offset.Zero) }
    var boardCell by remember { mutableFloatStateOf(0f) }

    val dragPiece = state.tray.getOrNull(drag.slot)

    // Figura barmoqdan biroz yuqorida, taxta katagi o'lchamida ko'rinadi (taxtaga nisbatan)
    fun pieceTopLeft(piece: Piece): Offset = drag.pointer - Offset(
        piece.shape.width * boardCell / 2,
        piece.shape.height * boardCell + lift,
    )

    fun dropTarget(piece: Piece): Pair<Int, Int>? {
        if (boardCell <= 0f) return null
        val topLeft = pieceTopLeft(piece)
        val row = (topLeft.y / boardCell).roundToInt()
        val col = (topLeft.x / boardCell).roundToInt()
        return if (state.board.canPlace(piece.shape, row, col)) row to col else null
    }

    // Barmoq har kadrda siljiydi, lekin soya faqat boshqa katakka o'tganda o'zgaradi.
    // derivedStateOf tufayli ekran har kadrda emas, faqat soya o'zgarganda qayta chiziladi.
    val ghost by remember(state, drag, lift) {
        derivedStateOf(structuralEqualityPolicy()) {
            val piece = state.tray.getOrNull(drag.slot) ?: return@derivedStateOf null
            val (row, col) = dropTarget(piece) ?: return@derivedStateOf null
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
                .align(Alignment.TopCenter)
                .safeDrawingPadding()
                .widthIn(max = MaxContentWidth)
                .fillMaxSize()
                .padding(ScreenPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(Modifier.fillMaxWidth()) {
                MenuButton(onClick = onHome, modifier = Modifier.align(Alignment.TopStart))
                Header(
                    score = state.score,
                    best = state.bestScore,
                    combo = state.combo,
                    modifier = Modifier.align(Alignment.TopCenter),
                )
            }
            Spacer(Modifier.height(16.dp))
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                // Odatda taxta ekran eniga teng; past ekranlarda (planshet, gorizontal) tray'ga joy qoldiriladi
                val boardSize = minOf(maxWidth, maxHeight - TrayHeight - 16.dp).coerceAtLeast(0.dp)
                Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                    BoardView(
                        board = state.board,
                        ghost = ghost,
                        clearEffect = clearEffect,
                        onPositioned = {
                            boardOrigin = it.positionInRoot()
                            boardCell = it.size.width.toFloat() / BOARD_SIZE
                        },
                        modifier = Modifier.size(boardSize),
                    )
                    Spacer(Modifier.weight(1f))
                    Tray(
                        state = state,
                        drag = drag,
                        onDragStart = { slot, position ->
                            if (!state.isGameOver) {
                                drag.slot = slot
                                drag.pointer = position - boardOrigin
                            }
                        },
                        onDragEnd = { completed ->
                            val target = state.tray.getOrNull(drag.slot)?.let(::dropTarget)
                            if (completed && target != null) {
                                haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                                onPlace(drag.slot, target.first, target.second)
                            }
                            drag.slot = -1
                        },
                    )
                    Spacer(Modifier.weight(1f))
                }
            }
        }

        // Sudralayotgan figura: pointer faqat chizish bosqichida o'qiladi — qayta kompozitsiya yo'q
        if (dragPiece != null && boardCell > 0f) {
            Canvas(Modifier.fillMaxSize()) {
                drawShape(
                    dragPiece.shape,
                    BlockColors[dragPiece.color],
                    boardOrigin + pieceTopLeft(dragPiece),
                    boardCell,
                )
            }
        }

        AnimatedVisibility(
            visible = state.isGameOver,
            enter = fadeIn(tween(300, delayMillis = 350)),
            exit = fadeOut(tween(150)),
        ) {
            GameOverOverlay(
                score = state.score,
                best = state.bestScore,
                isNewRecord = state.isNewRecord,
                onRestart = onRestart,
                onHome = onHome,
            )
        }
    }
}

@Composable
private fun Tray(
    state: GameState,
    drag: DragState,
    onDragStart: (slot: Int, position: Offset) -> Unit,
    onDragEnd: (completed: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier
            .fillMaxWidth()
            .height(TrayHeight),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        state.tray.forEachIndexed { slot, piece ->
            TraySlot(
                piece = piece,
                hidden = slot == drag.slot,
                fits = piece != null && state.board.fitsAnywhere(piece.shape),
                onDragStart = { position -> onDragStart(slot, position) },
                onDrag = { delta -> drag.pointer += delta },
                onDragEnd = onDragEnd,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            )
        }
    }
}

@Composable
private fun Header(score: Int, best: Int, combo: Int, modifier: Modifier = Modifier) {
    val animatedScore by animateIntAsState(score, label = "score")
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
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

/** Pauza belgisi: bosh menyuga qaytaradi (o'yin avtomatik saqlangan). */
@Composable
private fun MenuButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val description = stringResource(R.string.menu)
    Box(
        modifier
            .size(44.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.16f))
            .clickable(onClick = onClick, role = Role.Button)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(18.dp)) {
            val bar = size.width * 0.32f
            val radius = CornerRadius(bar * 0.35f)
            drawRoundRect(Color.White, Offset.Zero, Size(bar, size.height), radius)
            drawRoundRect(Color.White, Offset(size.width - bar, 0f), Size(bar, size.height), radius)
        }
    }
}

@Composable
private fun GameOverOverlay(
    score: Int,
    best: Int,
    isNewRecord: Boolean,
    onRestart: () -> Unit,
    onHome: () -> Unit,
) {
    val appear = remember { Animatable(0.85f) }
    LaunchedEffect(Unit) { appear.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = 300f)) }

    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.65f))
            .pointerInput(Unit) { awaitEachGesture { awaitFirstDown().consume() } },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier
                .graphicsLayer { scaleX = appear.value; scaleY = appear.value }
                .widthIn(max = 360.dp)
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(if (isNewRecord) R.string.new_record else R.string.game_over),
                color = if (isNewRecord) Color(0xFFFFD54F) else Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
            )
            Spacer(Modifier.height(16.dp))
            Text(text = score.toString(), color = Color.White, fontSize = 64.sp, fontWeight = FontWeight.Black)
            if (!isNewRecord) {
                Text(
                    text = stringResource(R.string.best_score, best),
                    color = Color(0xFFFFD54F),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(Modifier.height(36.dp))
            ChunkyButton(stringResource(R.string.play_again), onClick = onRestart, Modifier.fillMaxWidth())
            Spacer(Modifier.height(12.dp))
            ChunkyButton(
                stringResource(R.string.home),
                onClick = onHome,
                modifier = Modifier.fillMaxWidth(),
                color = ButtonBlue,
                height = 52.dp,
                fontSize = 20.sp,
            )
        }
    }
}

// region Preview'lar

private const val GROUP_SCREEN = "Screen"
private const val GROUP_HEADER = "Header"
private const val GROUP_TRAY = "Tray"
private const val GROUP_GAME_OVER = "Game over"

/** Sudrash holati: figura taxtaning ([row], [col]) katagi ustida turibdi. */
@Composable
private fun rememberPreviewDrag(slot: Int, piece: Piece, row: Int, col: Int): DragState {
    val density = LocalDensity.current
    val screenWidth = LocalWindowInfo.current.containerSize.width
    return remember(slot, row, col) {
        with(density) {
            val cell = (screenWidth - (ScreenPadding * 2 + BoardPadding * 2).toPx()) / BOARD_SIZE
            DragState(
                slot = slot,
                pointer = Offset(
                    (col + piece.shape.width / 2f) * cell,
                    (row + piece.shape.height) * cell + DragLift.toPx(),
                ),
            )
        }
    }
}

@Composable
private fun GamePreview(
    state: GameState,
    drag: DragState = remember { DragState() },
    clearEffect: ClearEffect = ClearEffect.None,
) {
    KubikTheme {
        GameContent(
            state = state,
            clearEffect = clearEffect,
            onPlace = { _, _, _ -> },
            onRestart = {},
            drag = drag,
        )
    }
}

@Preview(name = "Yangi o'yin", group = GROUP_SCREEN, showSystemUi = true)
@Composable
private fun GameNewPreview() {
    GamePreview(PreviewData.newGame)
}

@Preview(name = "O'yin o'rtasi", group = GROUP_SCREEN, showSystemUi = true)
@Composable
private fun GameMidPreview() {
    GamePreview(PreviewData.midGame)
}

@Preview(name = "Combo", group = GROUP_SCREEN, showSystemUi = true)
@Composable
private fun GameComboPreview() {
    GamePreview(PreviewData.combo)
}

@Preview(name = "Sudralmoqda — joy bor", group = GROUP_SCREEN, showSystemUi = true)
@Composable
private fun GameDraggingPreview() {
    GamePreview(
        PreviewData.midGame,
        drag = rememberPreviewDrag(slot = 0, piece = PreviewData.square, row = 1, col = 5),
    )
}

@Preview(name = "Sudralmoqda — joy yo'q", group = GROUP_SCREEN, showSystemUi = true)
@Composable
private fun GameDraggingBlockedPreview() {
    GamePreview(
        PreviewData.midGame,
        drag = rememberPreviewDrag(slot = 0, piece = PreviewData.square, row = 3, col = 4),
    )
}

@Preview(name = "Sudralmoqda — qatorlar tozalanadi", group = GROUP_SCREEN, showSystemUi = true)
@Composable
private fun GameDraggingClearsLinesPreview() {
    GamePreview(
        PreviewData.lastPiece,
        drag = rememberPreviewDrag(slot = 2, piece = PreviewData.single, row = 0, col = 0),
    )
}

@Preview(name = "Oxirgi figura", group = GROUP_SCREEN, showSystemUi = true)
@Composable
private fun GameLastPiecePreview() {
    GamePreview(PreviewData.lastPiece)
}

/** Interaktiv rejimda tozalanish animatsiyasi o'ynaydi. */
@Preview(name = "Tozalanish animatsiyasi", group = GROUP_SCREEN, showSystemUi = true)
@Composable
private fun GameClearingPreview() {
    GamePreview(PreviewData.midGame, clearEffect = ClearEffect(PreviewData.clearingRow, generation = 1))
}

@Preview(name = "O'yin tugadi — yangi rekord", group = GROUP_SCREEN, showSystemUi = true)
@Composable
private fun GameOverRecordScreenPreview() {
    GamePreview(PreviewData.gameOverRecord)
}

@Preview(name = "O'yin tugadi — rekordsiz", group = GROUP_SCREEN, showSystemUi = true)
@Composable
private fun GameOverNoRecordScreenPreview() {
    GamePreview(PreviewData.gameOverNoRecord)
}

@Preview(
    name = "Tungi rejim",
    group = GROUP_SCREEN,
    showSystemUi = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun GameNightPreview() {
    GamePreview(PreviewData.gameOverNoRecord)
}

@Preview(
    name = "Kichik telefon",
    group = GROUP_SCREEN,
    showSystemUi = true,
    device = "spec:width=360dp,height=640dp,dpi=320",
)
@Composable
private fun GameSmallPhonePreview() {
    GamePreview(PreviewData.midGame)
}

@Preview(name = "Katta shrift", group = GROUP_SCREEN, showSystemUi = true, fontScale = 1.5f)
@Composable
private fun GameLargeFontPreview() {
    GamePreview(PreviewData.combo)
}

@Preview(name = "Planshet", group = GROUP_SCREEN, showSystemUi = true, device = Devices.TABLET)
@Composable
private fun GameTabletPreview() {
    GamePreview(PreviewData.midGame)
}

private data class HeaderPreviewState(val score: Int, val best: Int, val combo: Int)

private class HeaderStateProvider : PreviewParameterProvider<HeaderPreviewState> {
    override val values = sequenceOf(
        HeaderPreviewState(score = 0, best = 0, combo = 0), // birinchi o'yin
        HeaderPreviewState(score = 356, best = 1240, combo = 0), // oddiy
        HeaderPreviewState(score = 512, best = 1240, combo = 2), // combo x2
        HeaderPreviewState(score = 1380, best = 1380, combo = 7), // rekord + katta combo
        HeaderPreviewState(score = 9_999_999, best = 9_999_999, combo = 0), // juda katta raqam
    )
}

@Preview(group = GROUP_HEADER, showBackground = true, backgroundColor = 0xFF4A6FC4, widthDp = 360)
@Composable
private fun HeaderPreview(@PreviewParameter(HeaderStateProvider::class) state: HeaderPreviewState) {
    Header(score = state.score, best = state.best, combo = state.combo)
}

private data class TraySlotPreviewState(val piece: Piece?, val hidden: Boolean, val fits: Boolean)

private class TraySlotStateProvider : PreviewParameterProvider<TraySlotPreviewState> {
    override val values = sequenceOf(
        TraySlotPreviewState(PreviewData.lShape, hidden = false, fits = true), // oddiy
        TraySlotPreviewState(PreviewData.bigSquare, hidden = false, fits = false), // sig'maydi — xira
        TraySlotPreviewState(PreviewData.line5, hidden = false, fits = true), // eng uzun figura
        TraySlotPreviewState(PreviewData.single, hidden = false, fits = true), // eng kichik figura
        TraySlotPreviewState(PreviewData.square, hidden = true, fits = true), // sudralmoqda — yashirin
        TraySlotPreviewState(null, hidden = false, fits = false), // ishlatilgan — bo'sh
    )
}

@Preview(group = GROUP_TRAY, showBackground = true, backgroundColor = 0xFF2B3F7E, widthDp = 120, heightDp = 140)
@Composable
private fun TraySlotPreview(@PreviewParameter(TraySlotStateProvider::class) state: TraySlotPreviewState) {
    TraySlot(
        piece = state.piece,
        hidden = state.hidden,
        fits = state.fits,
        onDragStart = {},
        onDrag = {},
        onDragEnd = {},
        modifier = Modifier.fillMaxSize(),
    )
}

/** Holat va sudralayotgan slot (-1 — hech biri). */
private class TrayStateProvider : PreviewParameterProvider<Pair<GameState, Int>> {
    override val values = sequenceOf(
        PreviewData.newGame to -1, // 3 ta figura
        PreviewData.midGame to -1, // bittasi ishlatilgan
        PreviewData.lastPiece to -1, // bitta qolgan
        PreviewData.newGame to 1, // o'rtadagisi sudralmoqda
        PreviewData.gameOverRecord to -1, // hech biri sig'maydi
    )
}

@Preview(group = GROUP_TRAY, showBackground = true, backgroundColor = 0xFF2B3F7E, widthDp = 380)
@Composable
private fun TrayPreview(@PreviewParameter(TrayStateProvider::class) value: Pair<GameState, Int>) {
    Tray(
        state = value.first,
        drag = remember { DragState(slot = value.second) },
        onDragStart = { _, _ -> },
        onDragEnd = {},
        modifier = Modifier.padding(16.dp),
    )
}

@Preview(name = "Yangi rekord", group = GROUP_GAME_OVER, showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun GameOverRecordPreview() {
    KubikTheme { GameOverOverlay(score = 1380, best = 1380, isNewRecord = true, onRestart = {}, onHome = {}) }
}

@Preview(name = "Rekordsiz", group = GROUP_GAME_OVER, showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun GameOverNoRecordPreview() {
    KubikTheme { GameOverOverlay(score = 640, best = 2500, isNewRecord = false, onRestart = {}, onHome = {}) }
}

@Preview(name = "Nol ochko", group = GROUP_GAME_OVER, showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun GameOverZeroPreview() {
    KubikTheme { GameOverOverlay(score = 0, best = 0, isNewRecord = false, onRestart = {}, onHome = {}) }
}

@Preview(name = "Katta raqamlar", group = GROUP_GAME_OVER, showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun GameOverHugeScorePreview() {
    KubikTheme { GameOverOverlay(score = 9_999_999, best = 9_999_999, isNewRecord = true, onRestart = {}, onHome = {}) }
}

@Preview(
    name = "Tungi rejim",
    group = GROUP_GAME_OVER,
    showBackground = true,
    widthDp = 360,
    heightDp = 640,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun GameOverNightPreview() {
    KubikTheme { GameOverOverlay(score = 640, best = 2500, isNewRecord = false, onRestart = {}, onHome = {}) }
}

// endregion
