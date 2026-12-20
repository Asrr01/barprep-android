package com.barprep.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.barprep.app.R
import com.barprep.app.data.BookEmblem

@Composable
fun BarPrepCupLogo(
    darkSurface: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
) {
    Image(
        painter = painterResource(id = R.drawable.barprep_logo),
        contentDescription = "BarPrep Logo",
        contentScale = ContentScale.Fit,
        modifier = modifier
            .size(width = size * 1.15f, height = size)
            .semantics { contentDescription = "BarPrep Logo" },
    )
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
            darkSurface = true,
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
