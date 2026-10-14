package uz.bakhrom.blast

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import uz.bakhrom.blast.ui.theme.BlockBlastTheme
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BlockBlastTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { _ ->
                    DragArea()
                }
            }
        }
    }
}

@Composable
fun DragArea(modifier: Modifier = Modifier) {
    val density = LocalDensity.current
    val itemSize = 120.dp
    val itemSizePx = with(density) { itemSize.toPx() }
    val startPosition = with(density) { Offset(24.dp.toPx(), 24.dp.toPx()) }

    val position = remember { Animatable(startPosition, Offset.VectorConverter) }
    val scope = rememberCoroutineScope()

    Box(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .offset { IntOffset(position.value.x.roundToInt(), position.value.y.roundToInt()) }
                .size(itemSize)
                .pointerInput(Unit) {
                    var dragStart = startPosition
                    detectDragGestures(
                        onDragStart = { dragStart = position.value },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            scope.launch { position.snapTo(position.value + dragAmount) }
                        },
                        onDragEnd = {
                            // Drop nuqtasi - elementning markazi
                            val center = position.value + Offset(itemSizePx / 2f, itemSizePx / 2f)
                            if (!isDropAllowed(center.x, center.y)) {
                                // ❌ Eski joyiga qaytadi
                                scope.launch { position.animateTo(dragStart) }
                            }
                            // ✅ Aks holda yangi joyda qoladi
                        },
                        onDragCancel = {
                            scope.launch { position.animateTo(dragStart) }
                        }
                    )
                }
        ) {
            Image(
                painter = painterResource(R.drawable.ic_launcher_background),
                contentDescription = null,
                modifier = Modifier.fillMaxSize()
            )
            Image(
                painter = painterResource(R.drawable.ic_launcher_foreground),
                contentDescription = null,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

fun isDropAllowed(x: Float, y: Float): Boolean {
    // 1️⃣ Faqat ma’lum zona ichida bo‘lsa
    return x in 200f..600f && y in 300f..800f
}

@Preview(showBackground = true)
@Composable
fun DragAreaPreview() {
    BlockBlastTheme {
        DragArea()
    }
}
