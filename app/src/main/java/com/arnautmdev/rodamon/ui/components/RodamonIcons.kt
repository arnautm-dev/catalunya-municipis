package com.arnautmdev.rodamon.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.arnautmdev.rodamon.data.model.AchievementIconType
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun HomeIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 22.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = Stroke(width = w * 0.085f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val path = Path().apply {
            moveTo(w * 0.16f, h * 0.46f)
            lineTo(w * 0.50f, h * 0.16f)
            lineTo(w * 0.84f, h * 0.46f)
            lineTo(w * 0.84f, h * 0.84f)
            lineTo(w * 0.16f, h * 0.84f)
            close()
        }
        drawPath(path, color = color, style = stroke)
    }
}

@Composable
fun TrophyIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 22.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = Stroke(width = w * 0.085f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val diamond = Path().apply {
            moveTo(w * 0.50f, h * 0.16f)
            lineTo(w * 0.84f, h * 0.50f)
            lineTo(w * 0.50f, h * 0.84f)
            lineTo(w * 0.16f, h * 0.50f)
            close()
        }
        drawPath(diamond, color = color, style = stroke)
        drawCircle(color = color, radius = w * 0.08f, center = Offset(w * 0.50f, h * 0.50f))
    }
}

@Composable
fun ProfileIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 22.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = Stroke(width = w * 0.085f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawCircle(
            color = color,
            radius = w * 0.17f,
            center = Offset(w * 0.50f, h * 0.34f),
            style = stroke
        )
        val body = Path().apply {
            moveTo(w * 0.22f, h * 0.82f)
            quadraticTo(w * 0.24f, h * 0.58f, w * 0.50f, h * 0.58f)
            quadraticTo(w * 0.76f, h * 0.58f, w * 0.78f, h * 0.82f)
        }
        drawPath(body, color = color, style = stroke)
    }
}

@Composable
fun SearchIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 18.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val stroke = Stroke(width = w * 0.10f, cap = StrokeCap.Round)
        drawCircle(
            color = color,
            radius = w * 0.28f,
            center = Offset(w * 0.43f, w * 0.43f),
            style = stroke
        )
        drawLine(
            color = color,
            start = Offset(w * 0.64f, w * 0.64f),
            end = Offset(w * 0.84f, w * 0.84f),
            strokeWidth = w * 0.10f,
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun BackIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 22.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = Stroke(width = w * 0.09f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val path = Path().apply {
            moveTo(w * 0.62f, h * 0.20f)
            lineTo(w * 0.30f, h * 0.50f)
            lineTo(w * 0.62f, h * 0.80f)
        }
        drawPath(path, color = color, style = stroke)
    }
}

@Composable
fun CheckIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 22.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = Stroke(width = w * 0.10f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val path = Path().apply {
            moveTo(w * 0.18f, h * 0.52f)
            lineTo(w * 0.40f, h * 0.74f)
            lineTo(w * 0.82f, h * 0.28f)
        }
        drawPath(path, color = color, style = stroke)
    }
}

@Composable
fun HeartIcon(
    color: Color,
    filled: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 22.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val path = Path().apply {
            moveTo(w * 0.50f, h * 0.82f)
            cubicTo(w * 0.18f, h * 0.60f, w * 0.10f, h * 0.36f, w * 0.26f, h * 0.22f)
            cubicTo(w * 0.36f, h * 0.14f, w * 0.46f, h * 0.20f, w * 0.50f, h * 0.30f)
            cubicTo(w * 0.54f, h * 0.20f, w * 0.64f, h * 0.14f, w * 0.74f, h * 0.22f)
            cubicTo(w * 0.90f, h * 0.36f, w * 0.82f, h * 0.60f, w * 0.50f, h * 0.82f)
            close()
        }
        if (filled) {
            drawPath(path, color = color)
        } else {
            drawPath(
                path,
                color = color,
                style = Stroke(width = w * 0.085f, join = StrokeJoin.Round, cap = StrokeCap.Round)
            )
        }
    }
}

@Composable
fun StarIcon(
    color: Color,
    fillFraction: Float,
    modifier: Modifier = Modifier,
    size: Dp = 26.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val outerR = this.size.minDimension * 0.44f
        val innerR = outerR * 0.45f
        val path = Path()
        for (i in 0 until 10) {
            val angle = Math.toRadians((-90 + i * 36).toDouble())
            val r = if (i % 2 == 0) outerR else innerR
            val x = cx + (r * cos(angle)).toFloat()
            val y = cy + (r * sin(angle)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        when {
            fillFraction >= 0.99f -> drawPath(path, color = color)
            fillFraction >= 0.4f -> {
                drawContext.canvas.save()
                drawContext.canvas.clipRect(0f, 0f, cx, this.size.height)
                drawPath(path, color = color)
                drawContext.canvas.restore()
                drawPath(
                    path,
                    color = color,
                    style = Stroke(width = this.size.width * 0.075f, join = StrokeJoin.Round)
                )
            }
            else -> drawPath(
                path,
                color = color,
                style = Stroke(width = this.size.width * 0.075f, join = StrokeJoin.Round)
            )
        }
    }
}

@Composable
fun AchievementGlyph(
    type: AchievementIconType,
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 20.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = Stroke(width = w * 0.095f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        when (type) {
            AchievementIconType.FIRST_STEP, AchievementIconType.SPARK -> {
                val p = Path().apply {
                    moveTo(w * 0.50f, h * 0.14f)
                    lineTo(w * 0.60f, h * 0.40f)
                    lineTo(w * 0.86f, h * 0.50f)
                    lineTo(w * 0.60f, h * 0.60f)
                    lineTo(w * 0.50f, h * 0.86f)
                    lineTo(w * 0.40f, h * 0.60f)
                    lineTo(w * 0.14f, h * 0.50f)
                    lineTo(w * 0.40f, h * 0.40f)
                    close()
                }
                drawPath(p, color = color)
            }
            AchievementIconType.COMPASS, AchievementIconType.ROUTE -> {
                drawCircle(color = color, radius = w * 0.34f, center = Offset(w / 2f, h / 2f), style = stroke)
                val needle = Path().apply {
                    moveTo(w * 0.50f, h * 0.28f)
                    lineTo(w * 0.62f, h * 0.50f)
                    lineTo(w * 0.50f, h * 0.72f)
                    lineTo(w * 0.38f, h * 0.50f)
                    close()
                }
                drawPath(needle, color = color)
            }
            AchievementIconType.MAP -> {
                val diamond = Path().apply {
                    moveTo(w * 0.50f, h * 0.16f)
                    lineTo(w * 0.84f, h * 0.50f)
                    lineTo(w * 0.50f, h * 0.84f)
                    lineTo(w * 0.16f, h * 0.50f)
                    close()
                }
                drawPath(diamond, color = color, style = stroke)
            }
            AchievementIconType.MOUNTAIN -> {
                val p = Path().apply {
                    moveTo(w * 0.14f, h * 0.78f)
                    lineTo(w * 0.46f, h * 0.26f)
                    lineTo(w * 0.62f, h * 0.54f)
                    lineTo(w * 0.72f, h * 0.40f)
                    lineTo(w * 0.86f, h * 0.78f)
                    close()
                }
                drawPath(p, color = color, style = stroke)
            }
            AchievementIconType.SEA -> {
                for (row in listOf(0.36f, 0.56f, 0.74f)) {
                    val p = Path().apply {
                        moveTo(w * 0.16f, h * row)
                        quadraticTo(w * 0.33f, h * (row - 0.10f), w * 0.50f, h * row)
                        quadraticTo(w * 0.67f, h * (row + 0.10f), w * 0.84f, h * row)
                    }
                    drawPath(p, color = color, style = stroke)
                }
            }
            AchievementIconType.FLAG -> {
                drawLine(color, Offset(w * 0.28f, h * 0.18f), Offset(w * 0.28f, h * 0.84f), strokeWidth = w * 0.095f, cap = StrokeCap.Round)
                val p = Path().apply {
                    moveTo(w * 0.28f, h * 0.22f)
                    lineTo(w * 0.76f, h * 0.34f)
                    lineTo(w * 0.28f, h * 0.50f)
                }
                drawPath(p, color = color, style = stroke)
            }
            AchievementIconType.HEART -> {
                val p = Path().apply {
                    moveTo(w * 0.50f, h * 0.78f)
                    cubicTo(w * 0.18f, h * 0.58f, w * 0.14f, h * 0.34f, w * 0.30f, h * 0.24f)
                    cubicTo(w * 0.40f, h * 0.18f, w * 0.48f, h * 0.26f, w * 0.50f, h * 0.34f)
                    cubicTo(w * 0.52f, h * 0.26f, w * 0.60f, h * 0.18f, w * 0.70f, h * 0.24f)
                    cubicTo(w * 0.86f, h * 0.34f, w * 0.82f, h * 0.58f, w * 0.50f, h * 0.78f)
                    close()
                }
                drawPath(p, color = color)
            }
            AchievementIconType.STAR -> {
                val cx = w / 2f
                val cy = h / 2f
                val outerR = w * 0.38f
                val innerR = outerR * 0.46f
                val p = Path()
                for (i in 0 until 10) {
                    val a = Math.toRadians((-90 + i * 36).toDouble())
                    val r = if (i % 2 == 0) outerR else innerR
                    val x = cx + (r * cos(a)).toFloat()
                    val y = cy + (r * sin(a)).toFloat()
                    if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
                }
                p.close()
                drawPath(p, color = color)
            }
            AchievementIconType.BOOK -> {
                drawRoundRect(
                    color = color,
                    topLeft = Offset(w * 0.22f, h * 0.18f),
                    size = Size(w * 0.56f, h * 0.64f),
                    cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
                    style = stroke
                )
                drawLine(color, Offset(w * 0.36f, h * 0.38f), Offset(w * 0.64f, h * 0.38f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
                drawLine(color, Offset(w * 0.36f, h * 0.54f), Offset(w * 0.58f, h * 0.54f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
            }
            AchievementIconType.CROWN -> {
                val p = Path().apply {
                    moveTo(w * 0.16f, h * 0.72f)
                    lineTo(w * 0.20f, h * 0.30f)
                    lineTo(w * 0.40f, h * 0.50f)
                    lineTo(w * 0.50f, h * 0.24f)
                    lineTo(w * 0.60f, h * 0.50f)
                    lineTo(w * 0.80f, h * 0.30f)
                    lineTo(w * 0.84f, h * 0.72f)
                    close()
                }
                drawPath(p, color = color, style = stroke)
            }
        }
    }
}

@Composable
fun ShareIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 20.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = Stroke(width = w * 0.10f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawCircle(color = color, radius = w * 0.14f, center = Offset(w * 0.78f, h * 0.26f), style = stroke)
        drawCircle(color = color, radius = w * 0.14f, center = Offset(w * 0.22f, h * 0.50f), style = stroke)
        drawCircle(color = color, radius = w * 0.14f, center = Offset(w * 0.78f, h * 0.74f), style = stroke)
        drawLine(color = color, start = Offset(w * 0.34f, h * 0.44f), end = Offset(w * 0.66f, h * 0.32f), strokeWidth = w * 0.10f, cap = StrokeCap.Round)
        drawLine(color = color, start = Offset(w * 0.34f, h * 0.56f), end = Offset(w * 0.66f, h * 0.68f), strokeWidth = w * 0.10f, cap = StrokeCap.Round)
    }
}
