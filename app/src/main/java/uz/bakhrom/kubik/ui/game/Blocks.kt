package uz.bakhrom.kubik.ui.game

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import uz.bakhrom.kubik.game.Shape
import uz.bakhrom.kubik.game.Shapes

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

private const val PREVIEW_GROUP = "Blocks"

@Preview(name = "Barcha ranglar", group = PREVIEW_GROUP, showBackground = true, backgroundColor = 0xFF1C2850)
@Composable
private fun BlockColorsPreview() {
    Canvas(
        Modifier
            .padding(8.dp)
            .size(width = (BlockColors.size * 48).dp, height = 144.dp)
    ) {
        val cell = size.width / BlockColors.size
        BlockColors.forEachIndexed { i, color ->
            // 1-qator: oddiy blok, 2-qator: soya (ghost), 3-qator: bo'sh katak
            drawBlock(color, Offset(i * cell + 4, 4f), cell - 8)
            drawEmptyCell(Offset(i * cell + 4, cell + 4), cell - 8)
            drawBlock(color, Offset(i * cell + 4, cell + 4), cell - 8, alpha = 0.4f)
            drawEmptyCell(Offset(i * cell + 4, cell * 2 + 4), cell - 8)
        }
    }
}

@Preview(name = "Barcha shakllar", group = PREVIEW_GROUP, showBackground = true, backgroundColor = 0xFF2B3F7E)
@Composable
private fun AllShapesPreview() {
    val columns = 6
    val rows = (Shapes.ALL.size + columns - 1) / columns
    Canvas(
        Modifier
            .padding(8.dp)
            .size(width = (columns * 72).dp, height = (rows * 72).dp)
    ) {
        val slot = size.width / columns
        val cell = slot / 6
        Shapes.ALL.forEachIndexed { i, shape ->
            val origin = Offset((i % columns) * slot, (i / columns) * slot)
            val topLeft = origin + Offset(
                (slot - shape.width * cell) / 2,
                (slot - shape.height * cell) / 2,
            )
            drawShape(shape, BlockColors[i % BlockColors.size], topLeft, cell)
        }
    }
}

private class ShapeProvider : PreviewParameterProvider<Shape> {
    override val values = Shapes.ALL.asSequence()
}

@Preview(name = "Shakl", group = PREVIEW_GROUP, showBackground = true, backgroundColor = 0xFF2B3F7E)
@Composable
private fun ShapePreview(@PreviewParameter(ShapeProvider::class) shape: Shape) {
    Canvas(
        Modifier
            .padding(8.dp)
            .size(width = (shape.width * 32).dp, height = (shape.height * 32).dp)
    ) {
        drawShape(shape, BlockColors[shape.cells.size % BlockColors.size], Offset.Zero, size.width / shape.width)
    }
}
