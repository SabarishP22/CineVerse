package com.kmp.cineverse.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun SearchIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 22.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = Stroke(width = size.toPx() * 0.09f, cap = StrokeCap.Round)
        val radius = this.size.minDimension * 0.28f
        val center = Offset(this.size.width * 0.42f, this.size.height * 0.42f)
        drawCircle(color = tint, radius = radius, center = center, style = stroke)
        drawLine(
            color = tint,
            start = Offset(center.x + radius * 0.7f, center.y + radius * 0.7f),
            end = Offset(this.size.width * 0.78f, this.size.height * 0.78f),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
fun BackIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = Stroke(width = size.toPx() * 0.09f, cap = StrokeCap.Round)
        val y = this.size.height / 2f
        drawLine(
            color = tint,
            start = Offset(this.size.width * 0.55f, y),
            end = Offset(this.size.width * 0.25f, y),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = tint,
            start = Offset(this.size.width * 0.25f, y),
            end = Offset(this.size.width * 0.42f, y - this.size.height * 0.18f),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = tint,
            start = Offset(this.size.width * 0.25f, y),
            end = Offset(this.size.width * 0.42f, y + this.size.height * 0.18f),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round,
        )
    }
}
