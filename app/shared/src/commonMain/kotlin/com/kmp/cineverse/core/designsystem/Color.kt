package com.kmp.cineverse.core.designsystem

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

val BackgroundDark = Color(0xFF090909)
val CardDark = Color(0xFF141414)
val AccentPink = Color(0xFFFF3D71)
val TextPrimary = Color(0xFFF5F5F5)
val TextSecondary = Color(0xFFB3B3B3)
val TextMuted = Color(0xFF737373)
val GlassWhite = Color(0x1AFFFFFF)
val GlassBorder = Color(0x33FFFFFF)
val RatingGold = Color(0xFFFFB800)
val OverlayGradientStart = Color(0x00090909)
val OverlayGradientEnd = Color(0xFF090909)

val HeroGradient = Brush.verticalGradient(
    colors = listOf(
        Color.Transparent,
        Color(0x66090909),
        Color(0xFF090909),
    ),
)

val HeroBannerLeftGradient = Brush.horizontalGradient(
    colorStops = arrayOf(
        0.0f to Color(0xE6090909),
        0.35f to Color(0xB3090909),
        0.65f to Color(0x66090909),
        1.0f to Color.Transparent,
    ),
)

val HeroBannerBottomGradient = Brush.verticalGradient(
    colors = listOf(
        Color.Transparent,
        Color(0x80090909),
        Color(0xFF090909),
    ),
)

val CardGradient = Brush.verticalGradient(
    colors = listOf(
        Color.Transparent,
        Color(0xCC141414),
    ),
)

val AccentGradient = Brush.horizontalGradient(
    colors = listOf(
        Color(0xFFFF3D71),
        Color(0xFFFF6B9D),
    ),
)
