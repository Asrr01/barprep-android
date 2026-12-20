package com.barprep.app.ui.components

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
import com.barprep.app.data.RecipeSpec

@Composable
fun BackChevronIcon(tint: Color, modifier: Modifier = Modifier, size: Dp = 18.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val path = Path().apply {
            moveTo(w * 0.65f, h * 0.20f)
            lineTo(w * 0.32f, h * 0.50f)
            lineTo(w * 0.65f, h * 0.80f)
        }
        drawPath(path, tint, style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun ForwardChevronIcon(tint: Color, modifier: Modifier = Modifier, size: Dp = 16.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val path = Path().apply {
            moveTo(w * 0.35f, h * 0.20f)
            lineTo(w * 0.68f, h * 0.50f)
            lineTo(w * 0.35f, h * 0.80f)
        }
        drawPath(path, tint, style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun CheckIcon(tint: Color, modifier: Modifier = Modifier, size: Dp = 16.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val path = Path().apply {
            moveTo(w * 0.20f, h * 0.52f)
            lineTo(w * 0.42f, h * 0.74f)
            lineTo(w * 0.82f, h * 0.28f)
        }
        drawPath(path, tint, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun CloseIcon(tint: Color, modifier: Modifier = Modifier, size: Dp = 16.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = 1.8.dp.toPx()
        drawLine(tint, Offset(w * 0.24f, h * 0.24f), Offset(w * 0.76f, h * 0.76f), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(tint, Offset(w * 0.76f, h * 0.24f), Offset(w * 0.24f, h * 0.76f), strokeWidth = stroke, cap = StrokeCap.Round)
    }
}

@Composable
fun ClockIcon(tint: Color, modifier: Modifier = Modifier, size: Dp = 14.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = 1.6.dp.toPx()
        drawCircle(tint, radius = w * 0.40f, style = Stroke(width = stroke))
        drawLine(tint, Offset(w * 0.5f, h * 0.5f), Offset(w * 0.5f, h * 0.26f), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(tint, Offset(w * 0.5f, h * 0.5f), Offset(w * 0.68f, h * 0.56f), strokeWidth = stroke, cap = StrokeCap.Round)
    }
}

@Composable
fun MoreDotsIcon(tint: Color, modifier: Modifier = Modifier, size: Dp = 18.dp) {
    Canvas(modifier = modifier.size(size)) {
        val r = 1.7.dp.toPx()
        val cy = this.size.height * 0.5f
        drawCircle(tint, radius = r, center = Offset(this.size.width * 0.24f, cy))
        drawCircle(tint, radius = r, center = Offset(this.size.width * 0.50f, cy))
        drawCircle(tint, radius = r, center = Offset(this.size.width * 0.76f, cy))
    }
}

@Composable
fun StarIcon(filled: Boolean, tint: Color, modifier: Modifier = Modifier, size: Dp = 20.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        val outerR = w * 0.44f
        val innerR = w * 0.19f
        val path = Path()
        for (i in 0 until 10) {
            val angle = Math.toRadians((i * 36.0) - 90.0)
            val r = if (i % 2 == 0) outerR else innerR
            val x = cx + (r * kotlin.math.cos(angle)).toFloat()
            val y = cy + (r * kotlin.math.sin(angle)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        if (filled) {
            drawPath(path, tint)
        } else {
            drawPath(path, tint, style = Stroke(width = 1.6.dp.toPx(), join = StrokeJoin.Round))
        }
    }
}

@Composable
fun SettingsIcon(tint: Color, modifier: Modifier = Modifier, size: Dp = 18.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = 1.8.dp.toPx()
        drawLine(tint, Offset(w * 0.16f, h * 0.30f), Offset(w * 0.84f, h * 0.30f), strokeWidth = stroke, cap = StrokeCap.Round)
        drawCircle(tint, radius = w * 0.10f, center = Offset(w * 0.36f, h * 0.30f))
        drawLine(tint, Offset(w * 0.16f, h * 0.70f), Offset(w * 0.84f, h * 0.70f), strokeWidth = stroke, cap = StrokeCap.Round)
        drawCircle(tint, radius = w * 0.10f, center = Offset(w * 0.64f, h * 0.70f))
    }
}

@Composable
fun TrashIcon(tint: Color, modifier: Modifier = Modifier, size: Dp = 16.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = 1.7.dp.toPx()
        drawLine(tint, Offset(w * 0.20f, h * 0.26f), Offset(w * 0.80f, h * 0.26f), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(tint, Offset(w * 0.38f, h * 0.16f), Offset(w * 0.62f, h * 0.16f), strokeWidth = stroke, cap = StrokeCap.Round)
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.26f, h * 0.26f),
            size = Size(w * 0.48f, h * 0.58f),
            cornerRadius = CornerRadius(3f, 3f),
            style = Stroke(width = stroke),
        )
    }
}

/**
 * Clean, minimal drink silhouette tailored to each recipe's glassware & temp.
 */
@Composable
fun DrinkVectorIllustration(
    recipe: RecipeSpec,
    primaryTint: Color,
    accentTint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 54.dp,
) {
    val isPrep = recipe.temp == "Prep"
    val isHot = recipe.temp == "Hot"
    val isYogurt = recipe.name.contains("Yogurt", ignoreCase = true)
    val isFrenchPress = recipe.name.contains("Brewed", ignoreCase = true) ||
        recipe.name.contains("Hazelnut", ignoreCase = true) ||
        recipe.name.contains("Latte Brew", ignoreCase = true)
    val isCollins = recipe.glassware.contains("Collins", ignoreCase = true)

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)

        when {
            isPrep -> {
                // Prep Squeeze Bottle / Syrup Carafe
                drawRoundRect(
                    color = primaryTint,
                    topLeft = Offset(w * 0.30f, h * 0.32f),
                    size = Size(w * 0.40f, h * 0.56f),
                    cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
                    style = stroke,
                )
                drawLine(primaryTint, Offset(w * 0.42f, h * 0.32f), Offset(w * 0.50f, h * 0.14f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
                drawLine(primaryTint, Offset(w * 0.58f, h * 0.32f), Offset(w * 0.50f, h * 0.14f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
                drawRect(
                    color = accentTint.copy(alpha = 0.35f),
                    topLeft = Offset(w * 0.34f, h * 0.54f),
                    size = Size(w * 0.32f, h * 0.28f),
                )
            }
            isHot && !isFrenchPress -> {
                // Hot Ceramic Mug with handle & subtle steam
                drawRoundRect(
                    color = primaryTint,
                    topLeft = Offset(w * 0.20f, h * 0.34f),
                    size = Size(w * 0.52f, h * 0.50f),
                    cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
                    style = stroke,
                )
                drawArc(
                    color = primaryTint,
                    startAngle = -80f,
                    sweepAngle = 160f,
                    useCenter = false,
                    topLeft = Offset(w * 0.64f, h * 0.42f),
                    size = Size(w * 0.20f, h * 0.28f),
                    style = stroke,
                )
                // Steam wisps
                drawArc(accentTint, 120f, 120f, false, Offset(w * 0.34f, h * 0.14f), Size(w * 0.10f, h * 0.16f), style = stroke)
                drawArc(accentTint, 120f, 120f, false, Offset(w * 0.50f, h * 0.12f), Size(w * 0.10f, h * 0.18f), style = stroke)
            }
            isFrenchPress -> {
                // French Press Carafe
                drawRoundRect(
                    color = primaryTint,
                    topLeft = Offset(w * 0.26f, h * 0.28f),
                    size = Size(w * 0.44f, h * 0.58f),
                    cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
                    style = stroke,
                )
                drawLine(accentTint, Offset(w * 0.48f, h * 0.14f), Offset(w * 0.48f, h * 0.62f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
                drawLine(accentTint, Offset(w * 0.30f, h * 0.62f), Offset(w * 0.66f, h * 0.62f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
                drawArc(primaryTint, -80f, 160f, false, Offset(w * 0.64f, h * 0.36f), Size(w * 0.18f, h * 0.32f), style = stroke)
            }
            isCollins -> {
                // Tall Collins Glass with Citrus Wheel
                drawRoundRect(
                    color = primaryTint,
                    topLeft = Offset(w * 0.30f, h * 0.22f),
                    size = Size(w * 0.40f, h * 0.66f),
                    cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
                    style = stroke,
                )
                drawCircle(
                    color = accentTint,
                    radius = w * 0.10f,
                    center = Offset(w * 0.66f, h * 0.24f),
                    style = stroke,
                )
                drawRect(
                    color = accentTint.copy(alpha = 0.28f),
                    topLeft = Offset(w * 0.34f, h * 0.50f),
                    size = Size(w * 0.32f, h * 0.34f),
                )
            }
            else -> {
                // Iced Cup with Straw (+ Boba/Nata pearls if Yogurt)
                val cup = Path().apply {
                    moveTo(w * 0.26f, h * 0.30f)
                    lineTo(w * 0.74f, h * 0.30f)
                    lineTo(w * 0.66f, h * 0.86f)
                    lineTo(w * 0.34f, h * 0.86f)
                    close()
                }
                drawPath(cup, primaryTint, style = stroke)
                // Straw
                drawLine(accentTint, Offset(w * 0.54f, h * 0.12f), Offset(w * 0.48f, h * 0.52f), strokeWidth = 2.4.dp.toPx(), cap = StrokeCap.Round)
                // Ice cube
                drawRoundRect(
                    color = accentTint.copy(alpha = 0.35f),
                    topLeft = Offset(w * 0.36f, h * 0.40f),
                    size = Size(w * 0.16f, h * 0.16f),
                    cornerRadius = CornerRadius(4f, 4f),
                )
                if (isYogurt) {
                    drawCircle(accentTint, radius = w * 0.045f, center = Offset(w * 0.42f, h * 0.76f))
                    drawCircle(accentTint, radius = w * 0.045f, center = Offset(w * 0.52f, h * 0.78f))
                    drawCircle(accentTint, radius = w * 0.045f, center = Offset(w * 0.58f, h * 0.74f))
                }
            }
        }
    }
}
