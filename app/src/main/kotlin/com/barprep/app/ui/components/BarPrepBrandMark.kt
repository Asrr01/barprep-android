package com.barprep.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.barprep.app.data.BookEmblem

/**
 * Chunky organic coffee cup badge with rounded right-side handle,
 * stacked bold rounded "BAR PREP" lettering, and thin Golden Crema (#D9B878) rim crescent.
 */
@Composable
fun BarPrepCupLogo(
    darkSurface: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
) {
    val cupBody = if (darkSurface) Color(0xFFEFEADF) else Color(0xFF6B8064)
    val lettering = if (darkSurface) Color(0xFF303D2E) else Color(0xFFEFEADF)
    val cremaCrescent = Color(0xFFD9B878)

    Box(
        modifier = modifier
            .size(width = size * 1.12f, height = size)
            .semantics { contentDescription = "BarPrep Logo" },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = this.size.width
            val h = this.size.height

            // Right-side rounded C-handle
            drawArc(
                color = cupBody,
                startAngle = -80f,
                sweepAngle = 160f,
                useCenter = false,
                topLeft = Offset(w * 0.64f, h * 0.28f),
                size = Size(w * 0.28f, h * 0.42f),
                style = Stroke(width = w * 0.11f, cap = StrokeCap.Round),
            )

            // Chunky organic cup body
            val bodyPath = Path().apply {
                val left = w * 0.08f
                val right = w * 0.78f
                val top = h * 0.14f
                val bottom = h * 0.90f
                moveTo(left, top)
                lineTo(right, top)
                cubicTo(
                    right + w * 0.02f, h * 0.55f,
                    right - w * 0.05f, bottom,
                    w * 0.43f, bottom,
                )
                cubicTo(
                    left + w * 0.03f, bottom,
                    left - w * 0.02f, h * 0.55f,
                    left, top,
                )
                close()
            }
            drawPath(bodyPath, color = cupBody)

            // Thin Golden Crema crescent inside the rim
            drawArc(
                color = cremaCrescent,
                startAngle = 15f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(w * 0.15f, h * 0.12f),
                size = Size(w * 0.56f, h * 0.15f),
                style = Stroke(width = h * 0.06f, cap = StrokeCap.Round),
            )
        }

        Column(
            modifier = Modifier
                .offset(x = (-size * 0.07f), y = size * 0.08f),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "BAR",
                color = lettering,
                fontSize = (size.value * 0.23f).sp,
                fontWeight = FontWeight.ExtraBold,
                lineHeight = (size.value * 0.23f).sp,
            )
            Text(
                text = "PREP",
                color = lettering,
                fontSize = (size.value * 0.23f).sp,
                fontWeight = FontWeight.ExtraBold,
                lineHeight = (size.value * 0.23f).sp,
            )
        }
    }
}

@Composable
fun BookEmblemIcon(
    emblem: BookEmblem,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 28.dp,
) {
    when (emblem) {
        BookEmblem.BARPREP_CUP -> BarPrepCupLogo(
            darkSurface = tint == Color(0xFFEFEADF) || tint == Color(0xFFD9B878),
            size = size,
            modifier = modifier,
        )
        BookEmblem.BOTANICAL_SPRIG -> Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            drawLine(
                color = tint,
                start = Offset(w * 0.5f, h * 0.9f),
                end = Offset(w * 0.5f, h * 0.15f),
                strokeWidth = w * 0.08f,
                cap = StrokeCap.Round,
            )
            drawOval(
                color = tint,
                topLeft = Offset(w * 0.16f, h * 0.38f),
                size = Size(w * 0.30f, h * 0.18f),
            )
            drawOval(
                color = tint,
                topLeft = Offset(w * 0.54f, h * 0.24f),
                size = Size(w * 0.30f, h * 0.18f),
            )
        }
        BookEmblem.COCKTAIL_SHAKER -> Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            drawRoundRect(
                color = tint,
                topLeft = Offset(w * 0.30f, h * 0.30f),
                size = Size(w * 0.40f, h * 0.58f),
                cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
            )
            drawRoundRect(
                color = tint,
                topLeft = Offset(w * 0.37f, h * 0.14f),
                size = Size(w * 0.26f, h * 0.14f),
                cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
            )
        }
        BookEmblem.COFFEE_BEAN -> Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            drawOval(
                color = tint,
                topLeft = Offset(w * 0.20f, h * 0.14f),
                size = Size(w * 0.60f, h * 0.72f),
            )
            drawArc(
                color = Color(0xFF303D2E),
                startAngle = -75f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(w * 0.40f, h * 0.20f),
                size = Size(w * 0.20f, h * 0.60f),
                style = Stroke(width = w * 0.07f, cap = StrokeCap.Round),
            )
        }
    }
}
