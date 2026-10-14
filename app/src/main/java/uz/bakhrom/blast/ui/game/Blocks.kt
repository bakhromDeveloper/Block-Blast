package uz.bakhrom.blast.ui.game

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import uz.bakhrom.blast.game.Shape

val BlockColors = listOf(
    Color(0xFFE53935), // qizil
    Color(0xFFFB8C00), // to'q sariq
    Color(0xFFFDD835), // sariq
    Color(0xFF43A047), // yashil
    Color(0xFF00ACC1), // havorang
    Color(0xFF1E88E5), // ko'k
    Color(0xFF8E24AA), // binafsha
)

val BackgroundTop = Color(0xFF4A6FC4)
val BackgroundBottom = Color(0xFF2B3F7E)
val BoardBackground = Color(0xFF1C2850)
val EmptyCell = Color(0xFF26355F)

/** Bitta 3D ko'rinishdagi blok (yorug' yuqori-chap, qorong'i pastki-o'ng qirralar). */
fun DrawScope.drawBlock(color: Color, topLeft: Offset, size: Float, alpha: Float = 1f) {
    val bevel = size * 0.14f
    val radius = CornerRadius(size * 0.12f)
    drawRoundRect(lerp(color, Color.Black, 0.35f), topLeft, Size(size, size), radius, alpha = alpha)
    drawRoundRect(
        lerp(color, Color.White, 0.35f), topLeft, Size(size - bevel, size - bevel), radius, alpha = alpha
    )
    drawRect(
        color, topLeft + Offset(bevel * 0.6f, bevel * 0.6f), Size(size - bevel * 1.2f, size - bevel * 1.2f),
        alpha = alpha
    )
}

fun DrawScope.drawEmptyCell(topLeft: Offset, size: Float) {
    drawRoundRect(EmptyCell, topLeft, Size(size, size), CornerRadius(size * 0.12f))
}

/** Figurani [topLeft] dan boshlab [cell] o'lchamli kataklar bilan chizadi. */
fun DrawScope.drawShape(shape: Shape, color: Color, topLeft: Offset, cell: Float, alpha: Float = 1f) {
    val gap = cell * 0.04f
    shape.cells.forEach { (r, c) ->
        drawBlock(color, topLeft + Offset(c * cell + gap, r * cell + gap), cell - gap * 2, alpha)
    }
}
