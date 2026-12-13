package com.freejam.raspisanie.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.freejam.raspisanie.ui.theme.LocalRasp
import com.freejam.raspisanie.ui.theme.NeonBlue
import com.freejam.raspisanie.ui.theme.NeonBrush
import com.freejam.raspisanie.ui.theme.NeonPink
import com.freejam.raspisanie.ui.theme.NeonPurple

/**
 * Спокойный строгий фон приложения: базовая заливка темы с едва заметной
 * архитектурной микро-сеткой и деликатными угловыми отблесками акцентов темы.
 * Изюминка «Терминала» — вертикальные штрихи «цифрового дождя».
 */
@Composable
fun RaspBackground(content: @Composable () -> Unit) {
    val p = LocalRasp.current
    Box(
        Modifier
            .fillMaxSize()
            .background(p.bg)
            .drawBehind {
                subtleGlow(
                    center = Offset(size.width * 0.88f, size.height * 0.06f),
                    radius = size.maxDimension * 0.42f,
                    color = p.purple,
                    alpha = if (p.isDark) 0.055f else 0.03f,
                )
                subtleGlow(
                    center = Offset(size.width * 0.12f, size.height * 0.94f),
                    radius = size.maxDimension * 0.38f,
                    color = p.blue,
                    alpha = if (p.isDark) 0.045f else 0.025f,
                )
                // Изюминка «Терминала»: матричный дождь
                if (p.id == "terminal") {
                    val step = 64.dp.toPx()
                    var x = step * 0.7f
                    var i = 0
                    while (x < size.width) {
                        val h = size.height * ((i % 3 + 2) / 7f)
                        val y0 = (i * step * 1.3f) % (size.height * 0.55f)
                        drawRect(
                            brush = Brush.verticalGradient(
                                listOf(p.blue.copy(alpha = 0.30f), Color.Transparent)
                            ),
                            topLeft = Offset(x, y0),
                            size = Size(2.dp.toPx(), h),
                        )
                        x += step
                        i++
                    }
                }
                architecturalGrid(
                    alpha = if (p.isDark) 0.024f else 0.018f,
                    crossColor = p.purple,
                )
            },
    ) {
        content()
    }
}

private fun DrawScope.subtleGlow(center: Offset, radius: Float, color: Color, alpha: Float) {
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(color.copy(alpha = alpha), Color.Transparent),
            center = center,
            radius = radius,
        ),
    )
}

private fun DrawScope.architecturalGrid(alpha: Float, crossColor: Color) {
    val step = 44.dp.toPx()
    val cross = 3.dp.toPx()
    val lineCol = Color.White.copy(alpha = alpha * 0.65f)
    val crossCol = crossColor.copy(alpha = alpha * 1.4f)

    var x = step
    while (x < size.width) {
        drawLine(lineCol, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
        x += step
    }
    var y = step
    while (y < size.height) {
        drawLine(lineCol, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
        y += step
    }
    x = step
    while (x < size.width) {
        y = step
        while (y < size.height) {
            drawLine(crossCol, Offset(x - cross, y), Offset(x + cross, y), strokeWidth = 1f)
            drawLine(crossCol, Offset(x, y - cross), Offset(x, y + cross), strokeWidth = 1f)
            y += step * 2
        }
        x += step * 2
    }
}

/** Тонкие HUD-уголки по краям недельной таблицы — кистью темы. */
fun Modifier.hudCorners(brush: Brush = NeonBrush): Modifier = this.drawBehind {
    val len = 14.dp.toPx()
    val sw = 1.5.dp.toPx()
    val off = 3.dp.toPx()
    fun corner(x: Float, y: Float, dx: Float, dy: Float) {
        drawLine(brush, Offset(x, y), Offset(x + dx * len, y), sw)
        drawLine(brush, Offset(x, y), Offset(x, y + dy * len), sw)
    }
    corner(-off, -off, 1f, 1f)
    corner(size.width + off, -off, -1f, 1f)
    corner(-off, size.height + off, 1f, -1f)
    corner(size.width + off, size.height + off, -1f, -1f)
}

/** Тонкая градиентная обводка со скруглением — кистью темы. */
fun Modifier.neonOutline(
    cornerRadius: Dp = 16.dp,
    width: Dp = 1.25.dp,
    alpha: Float = 0.85f,
    brush: Brush = NeonBrush,
): Modifier = this.drawBehind {
    drawRoundRect(
        brush = brush,
        cornerRadius = CornerRadius(cornerRadius.toPx()),
        style = Stroke(width.toPx()),
        alpha = alpha,
    )
}

/** Тонкая брендовая полоска снизу элемента (активный таб/чип) — кистью темы. */
fun Modifier.neonBottomBar(height: Dp = 2.dp, brush: Brush = NeonBrush): Modifier = this.drawBehind {
    val h = height.toPx()
    drawRect(
        brush = brush,
        topLeft = Offset(0f, size.height - h),
        size = Size(size.width, h),
    )
}

/**
 * Агрессивная восьмиугольная форма: все четыре угла срезаны под 45°.
 * Используется для центральной кнопки «Настройки» в нижнем баре.
 */
fun chamferedShape(cut: Dp): Shape = object : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val c = with(density) { cut.toPx() }
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(c, 0f)
            lineTo(w - c, 0f)
            lineTo(w, c)
            lineTo(w, h - c)
            lineTo(w - c, h)
            lineTo(c, h)
            lineTo(0f, h - c)
            lineTo(0f, c)
            close()
        }
        return Outline.Generic(path)
    }
}
