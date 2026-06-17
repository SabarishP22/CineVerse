package com.kmp.cineverse.presentation.components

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
import androidx.compose.ui.graphics.drawscope.Fill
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

@Composable
fun HomeIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    filled: Boolean = false,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val path = Path().apply {
            moveTo(w * 0.5f, h * 0.18f)
            lineTo(w * 0.82f, h * 0.42f)
            lineTo(w * 0.82f, h * 0.78f)
            lineTo(w * 0.58f, h * 0.78f)
            lineTo(w * 0.58f, h * 0.58f)
            lineTo(w * 0.42f, h * 0.58f)
            lineTo(w * 0.42f, h * 0.78f)
            lineTo(w * 0.18f, h * 0.78f)
            lineTo(w * 0.18f, h * 0.42f)
            close()
        }
        if (filled) {
            drawPath(path, color = tint, style = Fill)
        } else {
            drawPath(path, color = tint, style = Stroke(width = size.toPx() * 0.08f, cap = StrokeCap.Round))
        }
    }
}

@Composable
fun DiscoverIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    filled: Boolean = false,
) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = Stroke(width = size.toPx() * 0.08f, cap = StrokeCap.Round)
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val r = this.size.minDimension * 0.32f
        if (filled) {
            drawCircle(color = tint, radius = r, center = Offset(cx, cy))
            drawCircle(color = Color(0xFF0F0C1D), radius = r * 0.35f, center = Offset(cx, cy))
        } else {
            drawCircle(color = tint, radius = r, center = Offset(cx, cy), style = stroke)
            drawLine(
                color = tint,
                start = Offset(cx, cy - r * 0.3f),
                end = Offset(cx, cy + r * 0.3f),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = tint,
                start = Offset(cx - r * 0.3f, cy),
                end = Offset(cx + r * 0.3f, cy),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round,
            )
        }
    }
}

@Composable
fun SavedIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    filled: Boolean = false,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val path = Path().apply {
            moveTo(w * 0.5f, h * 0.82f)
            cubicTo(w * 0.35f, h * 0.68f, w * 0.18f, h * 0.55f, w * 0.18f, h * 0.38f)
            cubicTo(w * 0.18f, h * 0.24f, w * 0.28f, h * 0.16f, w * 0.4f, h * 0.16f)
            cubicTo(w * 0.46f, h * 0.16f, w * 0.5f, h * 0.2f, w * 0.5f, h * 0.2f)
            cubicTo(w * 0.5f, h * 0.2f, w * 0.54f, h * 0.16f, w * 0.6f, h * 0.16f)
            cubicTo(w * 0.72f, h * 0.16f, w * 0.82f, h * 0.24f, w * 0.82f, h * 0.38f)
            cubicTo(w * 0.82f, h * 0.55f, w * 0.65f, h * 0.68f, w * 0.5f, h * 0.82f)
            close()
        }
        if (filled) {
            drawPath(path, color = tint, style = Fill)
        } else {
            drawPath(path, color = tint, style = Stroke(width = size.toPx() * 0.08f, cap = StrokeCap.Round))
        }
    }
}

@Composable
fun ProfileIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    filled: Boolean = false,
) {
    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width / 2f
        val headR = this.size.minDimension * 0.18f
        if (filled) {
            drawCircle(color = tint, radius = headR, center = Offset(cx, this.size.height * 0.34f))
            drawRoundRect(
                color = tint,
                topLeft = Offset(cx - this.size.width * 0.28f, this.size.height * 0.52f),
                size = Size(this.size.width * 0.56f, this.size.height * 0.34f),
                cornerRadius = CornerRadius(this.size.width * 0.28f),
            )
        } else {
            val stroke = Stroke(width = size.toPx() * 0.08f, cap = StrokeCap.Round)
            drawCircle(color = tint, radius = headR, center = Offset(cx, this.size.height * 0.34f), style = stroke)
            drawArc(
                color = tint,
                startAngle = 200f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(cx - this.size.width * 0.32f, this.size.height * 0.52f),
                size = Size(this.size.width * 0.64f, this.size.height * 0.38f),
                style = stroke,
            )
        }
    }
}

@Composable
fun PlayIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    iconSize: Dp = 28.dp,
) {
    Canvas(modifier = modifier.size(iconSize)) {
        val canvasWidth = this.size.width
        val canvasHeight = this.size.height
        val path = Path().apply {
            moveTo(canvasWidth * 0.35f, canvasHeight * 0.25f)
            lineTo(canvasWidth * 0.75f, canvasHeight * 0.5f)
            lineTo(canvasWidth * 0.35f, canvasHeight * 0.75f)
            close()
        }
        drawPath(path, color = tint, style = Fill)
    }
}

@Composable
fun HeartIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
    filled: Boolean = false,
) {
    SavedIcon(tint = tint, modifier = modifier, size = size, filled = filled)
}

@Composable
fun ThumbsUpIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = Stroke(width = size.toPx() * 0.09f, cap = StrokeCap.Round)
        drawLine(
            color = tint,
            start = Offset(this.size.width * 0.35f, this.size.height * 0.75f),
            end = Offset(this.size.width * 0.35f, this.size.height * 0.45f),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round,
        )
        drawArc(
            color = tint,
            startAngle = 200f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(this.size.width * 0.28f, this.size.height * 0.18f),
            size = Size(this.size.width * 0.42f, this.size.height * 0.35f),
            style = stroke,
        )
    }
}

@Composable
fun MenuIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = Stroke(width = size.toPx() * 0.08f, cap = StrokeCap.Round)
        val startX = this.size.width * 0.2f
        val endX = this.size.width * 0.8f
        listOf(0.32f, 0.5f, 0.68f).forEach { fraction ->
            val y = this.size.height * fraction
            drawLine(
                color = tint,
                start = Offset(startX, y),
                end = Offset(endX, y),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round,
            )
        }
    }
}

@Composable
fun MoreIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width / 2f
        val r = size.toPx() * 0.055f
        listOf(0.28f, 0.5f, 0.72f).forEach { fraction ->
            drawCircle(
                color = tint,
                radius = r,
                center = Offset(cx, this.size.height * fraction),
            )
        }
    }
}

@Composable
fun StarIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 16.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val outerR = this.size.minDimension * 0.45f
        val innerR = outerR * 0.4f
        val path = Path()
        for (i in 0 until 10) {
            val r = if (i % 2 == 0) outerR else innerR
            val angle = (-90 + i * 36) * kotlin.math.PI / 180.0
            val x = cx + (r * kotlin.math.cos(angle)).toFloat()
            val y = cy + (r * kotlin.math.sin(angle)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        drawPath(path, color = tint, style = Fill)
    }
}

@Composable
fun ProductsIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 22.dp,
    filled: Boolean = false,
) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = Stroke(width = size.toPx() * 0.085f, cap = StrokeCap.Round)
        val w = this.size.width
        val h = this.size.height
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.22f, h * 0.3f),
            size = Size(w * 0.56f, h * 0.52f),
            cornerRadius = CornerRadius(w * 0.1f),
            style = if (filled) Fill else stroke,
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.34f, h * 0.3f),
            end = Offset(w * 0.42f, h * 0.18f),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.66f, h * 0.3f),
            end = Offset(w * 0.58f, h * 0.18f),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
fun BellIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 22.dp,
    filled: Boolean = false,
) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = Stroke(width = size.toPx() * 0.085f, cap = StrokeCap.Round)
        val w = this.size.width
        val h = this.size.height
        val path = Path().apply {
            moveTo(w * 0.5f, h * 0.16f)
            cubicTo(w * 0.68f, h * 0.16f, w * 0.78f, h * 0.3f, w * 0.78f, h * 0.46f)
            lineTo(w * 0.78f, h * 0.62f)
            cubicTo(w * 0.78f, h * 0.72f, w * 0.7f, h * 0.78f, w * 0.62f, h * 0.78f)
            lineTo(w * 0.38f, h * 0.78f)
            cubicTo(w * 0.3f, h * 0.78f, w * 0.22f, h * 0.72f, w * 0.22f, h * 0.62f)
            lineTo(w * 0.22f, h * 0.46f)
            cubicTo(w * 0.22f, h * 0.3f, w * 0.32f, h * 0.16f, w * 0.5f, h * 0.16f)
            close()
        }
        if (filled) {
            drawPath(path, color = tint, style = Fill)
        } else {
            drawPath(path, color = tint, style = stroke)
        }
        drawArc(
            color = tint,
            startAngle = 10f,
            sweepAngle = 160f,
            useCenter = false,
            topLeft = Offset(w * 0.34f, h * 0.8f),
            size = Size(w * 0.32f, h * 0.12f),
            style = stroke,
        )
    }
}

@Composable
fun ChevronLeftIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = Stroke(width = size.toPx() * 0.09f, cap = StrokeCap.Round)
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val half = this.size.minDimension * 0.18f
        drawLine(
            color = tint,
            start = Offset(cx + half * 0.35f, cy - half),
            end = Offset(cx - half * 0.65f, cy),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = tint,
            start = Offset(cx - half * 0.65f, cy),
            end = Offset(cx + half * 0.35f, cy + half),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
fun ChevronRightIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = Stroke(width = size.toPx() * 0.09f, cap = StrokeCap.Round)
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val half = this.size.minDimension * 0.18f
        drawLine(
            color = tint,
            start = Offset(cx - half * 0.35f, cy - half),
            end = Offset(cx + half * 0.65f, cy),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = tint,
            start = Offset(cx + half * 0.65f, cy),
            end = Offset(cx - half * 0.35f, cy + half),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
fun CoinIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 18.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = Stroke(width = size.toPx() * 0.09f, cap = StrokeCap.Round)
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val radius = this.size.minDimension * 0.38f
        drawCircle(color = tint, radius = radius, center = Offset(cx, cy), style = stroke)
        drawLine(
            color = tint,
            start = Offset(cx - radius * 0.35f, cy),
            end = Offset(cx + radius * 0.35f, cy),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = tint,
            start = Offset(cx, cy - radius * 0.35f),
            end = Offset(cx, cy + radius * 0.35f),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
fun JobsListIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 22.dp,
    filled: Boolean = false,
) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = Stroke(width = size.toPx() * 0.085f, cap = StrokeCap.Round)
        val w = this.size.width
        val h = this.size.height
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.24f, h * 0.16f),
            size = Size(w * 0.52f, h * 0.68f),
            cornerRadius = CornerRadius(w * 0.08f),
            style = if (filled) Fill else stroke,
        )
        listOf(0.34f, 0.5f, 0.66f).forEach { yFraction ->
            drawLine(
                color = tint,
                start = Offset(w * 0.36f, h * yFraction),
                end = Offset(w * 0.64f, h * yFraction),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round,
            )
        }
    }
}
