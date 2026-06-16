package com.kmp.cineverse.core.designsystem

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

val BackgroundDark = Color(0xFF0F0C1D)
val BackgroundElevated = Color(0xFF1A1628)
val CardDark = Color(0xFF1E1A30)
val SurfacePurple = Color(0xFF2A2340)
val AccentPurple = Color(0xFF6347EB)
val AccentPurpleLight = Color(0xFF8B6FF7)
val AccentPink = AccentPurple
val TextPrimary = Color(0xFFF5F5F5)
val TextSecondary = Color(0xFFB8B3CC)
val TextMuted = Color(0xFF7A7590)
val GlassWhite = Color(0x24FFFFFF)
val GlassBorder = Color(0x40FFFFFF)
val GlassPurple = Color(0x336347EB)
val RatingGold = Color(0xFFFFB800)
val HeartRed = Color(0xFFFF4D6D)
val OverlayGradientStart = Color(0x000F0C1D)
val OverlayGradientEnd = Color(0xFF0F0C1D)

val HeroGradient = Brush.verticalGradient(
    colors = listOf(
        Color.Transparent,
        Color(0x660F0C1D),
        Color(0xFF0F0C1D),
    ),
)

val HeroBannerLeftGradient = Brush.horizontalGradient(
    colorStops = arrayOf(
        0.0f to Color(0xE60F0C1D),
        0.35f to Color(0xB30F0C1D),
        0.65f to Color(0x660F0C1D),
        1.0f to Color.Transparent,
    ),
)

val HeroBannerBottomGradient = Brush.verticalGradient(
    colors = listOf(
        Color.Transparent,
        Color(0x800F0C1D),
        Color(0xFF0F0C1D),
    ),
)

val WelcomeGradient = Brush.verticalGradient(
    colors = listOf(
        Color(0x400F0C1D),
        Color(0xCC0F0C1D),
        Color(0xFF0F0C1D),
    ),
)

val CardGradient = Brush.verticalGradient(
    colors = listOf(
        Color.Transparent,
        Color(0xCC1E1A30),
    ),
)

val AccentGradient = Brush.horizontalGradient(
    colors = listOf(
        Color(0xFF6347EB),
        Color(0xFF8B6FF7),
    ),
)

val GlassBarGradient = Brush.verticalGradient(
    colors = listOf(
        Color.Transparent,
        Color(0x990F0C1D),
        Color(0xE60F0C1D),
    ),
)

val NavBarBackground = Color(0xFF141414)
val NavBarBorder = Color(0xFF3A3A3A)
val NavInactiveCircle = Color(0xFF262626)
val NavActiveGreen = Color(0xFFD4F54A)
val NavActiveLabel = Color(0xFF111111)
