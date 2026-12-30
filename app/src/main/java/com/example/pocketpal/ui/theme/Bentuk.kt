package com.example.pocketpal.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

/** Jajargenjang condong ke kanan (atas bergeser ke kanan sebesar [miring]). */
class BentukMiring(private val miring: Dp = 10.dp) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val s = with(density) { miring.toPx() }.coerceAtMost(size.width / 2f)
        val path = Path().apply {
            moveTo(s, 0f)
            lineTo(size.width, 0f)
            lineTo(size.width - s, size.height)
            lineTo(0f, size.height)
            close()
        }
        return Outline.Generic(path)
    }
}

/** Blok bayangan keras tanpa blur. Beri padding end dan bottom sebesar [offset] sebelum modifier ini. */
fun Modifier.bayanganKeras(bentuk: Shape, warna: Color, offset: Dp = 4.dp): Modifier =
    drawBehind {
        val o = offset.toPx()
        translate(left = o, top = o) {
            drawOutline(outline = bentuk.createOutline(size, layoutDirection, this), color = warna)
        }
    }

private val Tajam = RoundedCornerShape(0.dp)

val BentukSiku = Shapes(
    extraSmall = Tajam,
    small = Tajam,
    medium = Tajam,
    large = Tajam,
    extraLarge = Tajam
)