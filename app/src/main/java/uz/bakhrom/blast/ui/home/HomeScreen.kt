package uz.bakhrom.blast.ui.home

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.bakhrom.blast.R
import uz.bakhrom.blast.ui.common.ButtonBlue
import uz.bakhrom.blast.ui.common.ChunkyButton
import uz.bakhrom.blast.ui.game.BackgroundBottom
import uz.bakhrom.blast.ui.game.BackgroundTop
import uz.bakhrom.blast.ui.game.BlockColors
import uz.bakhrom.blast.ui.game.drawBlock
import uz.bakhrom.blast.ui.theme.KubikTheme
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun HomeScreen(
    best: Int,
    canContinue: Boolean,
    onContinue: () -> Unit,
    onNewGame: () -> Unit,
) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(BackgroundTop, BackgroundBottom)))
    ) {
        FloatingBlocks(Modifier.fillMaxSize())

        Column(
            Modifier
                .align(Alignment.Center)
                .safeDrawingPadding()
                .widthIn(max = 420.dp)
                .fillMaxSize()
                .padding(horizontal = 32.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.weight(1f))
            Logo(Modifier.size(168.dp))
            Spacer(Modifier.height(20.dp))
            Text(
                text = stringResource(R.string.app_name),
                style = TextStyle(
                    color = Color.White,
                    fontSize = 64.sp,
                    fontWeight = FontWeight.Black,
                    shadow = Shadow(Color(0x66000000), Offset(0f, 8f), blurRadius = 6f),
                ),
            )
            Text(
                text = stringResource(R.string.tagline),
                color = Color(0xFFFFD54F),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.weight(1f))
            BestScore(best)
            Spacer(Modifier.height(28.dp))
            if (canContinue) {
                ChunkyButton(stringResource(R.string.continue_game), onClick = onContinue, Modifier.fillMaxWidth())
                Spacer(Modifier.height(12.dp))
                ChunkyButton(
                    stringResource(R.string.new_game),
                    onClick = onNewGame,
                    modifier = Modifier.fillMaxWidth(),
                    color = ButtonBlue,
                    height = 52.dp,
                    fontSize = 20.sp,
                )
            } else {
                ChunkyButton(stringResource(R.string.play), onClick = onNewGame, Modifier.fillMaxWidth())
            }
            Spacer(Modifier.weight(0.6f))
        }
    }
}

@Composable
private fun BestScore(best: Int) {
    Row(
        Modifier
            .background(Color(0x33000000), RoundedCornerShape(50))
            .padding(horizontal = 22.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text("👑", fontSize = 22.sp)
        Text(
            text = stringResource(R.string.best_label),
            color = Color.White.copy(alpha = 0.8f),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = best.toString(),
            color = Color(0xFFFFD54F),
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
        )
    }
}

/** Ikonkadagi 3x3 to'r: o'rtadagi yuqori blok sekin "suzib" turadi, yulduzchalar yonib-o'chadi. */
@Composable
private fun Logo(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "logo")
    val bob by transition.animateFloat(
        0f, 1f, infiniteRepeatable(tween(1400), RepeatMode.Reverse), label = "bob"
    )
    val twinkle by transition.animateFloat(
        0f, 1f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "twinkle"
    )
    Canvas(modifier) {
        val gap = size.minDimension * 0.04f
        val maxLift = 0.34f // katak ulushida
        val cell = (size.height - gap * 2) / (3 + maxLift)
        val left = (size.width - (cell * 3 + gap * 2)) / 2
        val top = cell * maxLift
        val lift = cell * (0.22f + 0.12f * bob)
        LogoLayout.forEach { (row, col, color) ->
            val dy = if (row == 0 && col == 1) -lift else 0f
            drawBlock(BlockColors[color], Offset(left + col * (cell + gap), top + row * (cell + gap) + dy), cell)
        }
        drawSpark(Offset(left + cell * 2.3f, top * 0.55f), cell * (0.16f + 0.06f * twinkle))
        drawSpark(Offset(left + cell * 0.75f, top * 0.7f), cell * (0.12f - 0.04f * twinkle))
    }
}

// (qator, ustun, rang indeksi) — BlockColors: 0 qizil, 1 to'q sariq, 2 sariq, 3 yashil, 4 havorang, 5 ko'k, 6 binafsha
private val LogoLayout = listOf(
    Triple(0, 0, 1), Triple(0, 1, 2), Triple(0, 2, 4),
    Triple(1, 0, 0), Triple(1, 1, 6), Triple(1, 2, 2),
    Triple(2, 0, 3), Triple(2, 1, 5), Triple(2, 2, 1),
)

private fun DrawScope.drawSpark(center: Offset, r: Float) {
    val k = r * 0.28f
    val path = Path().apply {
        moveTo(center.x, center.y - r)
        lineTo(center.x + k, center.y - k); lineTo(center.x + r, center.y); lineTo(center.x + k, center.y + k)
        lineTo(center.x, center.y + r); lineTo(center.x - k, center.y + k); lineTo(center.x - r, center.y)
        lineTo(center.x - k, center.y - k); close()
    }
    drawPath(path, Color.White)
}

private class Floater(val x: Float, val phase: Float, val size: Float, val speed: Int, val color: Int, val spin: Float)

/** Fonda sekin ko'tarilib boradigan xira bloklar. Animatsiya faqat chizish bosqichida o'qiladi. */
@Composable
private fun FloatingBlocks(modifier: Modifier = Modifier) {
    val floaters = remember {
        val rnd = Random(11)
        List(14) {
            Floater(
                x = rnd.nextFloat(),
                phase = rnd.nextFloat(),
                size = 22f + rnd.nextFloat() * 34f,
                speed = 1 + rnd.nextInt(3),
                color = rnd.nextInt(BlockColors.size),
                spin = rnd.nextFloat() * 2 - 1,
            )
        }
    }
    val t by rememberInfiniteTransition(label = "floaters").animateFloat(
        0f, 1f, infiniteRepeatable(tween(36_000, easing = LinearEasing)), label = "t"
    )
    Canvas(modifier) {
        floaters.forEach { f ->
            val px = f.size * density
            val progress = (f.phase + t * f.speed) % 1f
            val y = size.height + px - progress * (size.height + px * 2)
            val x = f.x * (size.width - px) + sin((progress * 2 * PI).toFloat()) * px * 0.4f
            rotate(f.spin * 40f * progress, pivot = Offset(x + px / 2, y + px / 2)) {
                drawBlock(BlockColors[f.color], Offset(x, y), px, alpha = 0.16f)
            }
        }
    }
}

@Preview(name = "Birinchi kirish", showSystemUi = true)
@Composable
private fun HomeFirstPreview() {
    KubikTheme { HomeScreen(best = 0, canContinue = false, onContinue = {}, onNewGame = {}) }
}

@Preview(name = "Davom ettirish mumkin", showSystemUi = true)
@Composable
private fun HomeContinuePreview() {
    KubikTheme { HomeScreen(best = 2480, canContinue = true, onContinue = {}, onNewGame = {}) }
}

@Preview(name = "Kichik telefon", showSystemUi = true, device = "spec:width=360dp,height=640dp,dpi=320")
@Composable
private fun HomeSmallPreview() {
    KubikTheme { HomeScreen(best = 2480, canContinue = true, onContinue = {}, onNewGame = {}) }
}
