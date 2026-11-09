package uz.bakhrom.blast.ui.common

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val ButtonGreen = Color(0xFF43A047)
val ButtonBlue = Color(0xFF1E88E5)

/** Bloklar uslubidagi "qalin" 3D tugma: bosilganda pastga cho'kadi. */
@Composable
fun ChunkyButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = ButtonGreen,
    height: Dp = 64.dp,
    fontSize: TextUnit = 24.sp,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val depth = 6.dp
    val sink by animateDpAsState(if (pressed) depth else 0.dp, tween(durationMillis = 60), label = "sink")
    val shape = RoundedCornerShape(18.dp)

    Box(
        modifier
            .height(height + depth)
            .clickable(interaction, indication = null, role = Role.Button, onClick = onClick)
    ) {
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(height)
                .background(lerp(color, Color.Black, 0.3f), shape)
        )
        Box(
            Modifier
                .offset { IntOffset(0, sink.roundToPx()) }
                .fillMaxWidth()
                .height(height)
                .background(Brush.verticalGradient(listOf(lerp(color, Color.White, 0.18f), color)), shape),
            contentAlignment = Alignment.Center,
        ) {
            Text(text, color = Color.White, fontSize = fontSize, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF2B3F7E)
@Composable
private fun ChunkyButtonPreview() {
    Column(Modifier.padding(16.dp).width(280.dp)) {
        ChunkyButton("Davom etish", onClick = {})
        ChunkyButton("Yangi o'yin", onClick = {}, color = ButtonBlue, height = 52.dp, fontSize = 20.sp)
    }
}
