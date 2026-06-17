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

// Blog dashboard (light theme)
val BlogBackground = Color(0xFFF4F5F7)
val BlogSurface = Color(0xFFFFFFFF)
val BlogSurfaceMuted = Color(0xFFE8EAED)
val BlogTextPrimary = Color(0xFF1A1D26)
val BlogTextSecondary = Color(0xFF5C6370)
val BlogTextMuted = Color(0xFF8B919A)
val BlogAccentTeal = Color(0xFF2BBBAD)
val BlogAccentYellow = Color(0xFFF5C518)
val BlogHeroDark = Color(0xFF1E2230)

// Shop / e-commerce theme
val ShopBackground = Color(0xFFFAF8F4)
val ShopSurface = Color(0xFFFFFFFF)
val ShopGreen = Color(0xFF1B4332)
val ShopGreenLight = Color(0xFF2D6A4F)
val ShopOrange = Color(0xFFE76F2C)
val ShopOrangeLight = Color(0xFFF4A261)
val ShopCream = Color(0xFFFFF8F0)
val ShopTextPrimary = Color(0xFF1B4332)
val ShopTextSecondary = Color(0xFF52796F)
val ShopTextMuted = Color(0xFF8A9A94)
val ShopDiscountBadge = Color(0xFFFFD166)

// Job search dashboard (LuckyJob-inspired)
val JobBackground = Color(0xFFF3F4F6)
val JobHeaderDark = Color(0xFF111827)
val JobHeaderSurface = Color(0xFF1F2937)
val JobAccentBlue = Color(0xFF3B82F6)
val JobAccentBlueLight = Color(0xFF60A5FA)
val JobTextPrimary = Color(0xFF111827)
val JobTextSecondary = Color(0xFF6B7280)
val JobTextMuted = Color(0xFF9CA3AF)
val JobSurface = Color(0xFFFFFFFF)
val JobPromoDark = Color(0xFF0F0F0F)
val JobBorder = Color(0xFFE5E7EB)
val JobTagBackground = Color(0xFFF9FAFB)
val JobCardPeach = Color(0xFFFFE8DC)
val JobCardMint = Color(0xFFDFF7E8)
val JobCardLavender = Color(0xFFE8DEFF)
val JobCardBlue = Color(0xFFDCEEFF)
val JobCardPink = Color(0xFFFFE0EB)
val JobCardYellow = Color(0xFFFFF3D6)

val JobCardPastels = listOf(
    JobCardPeach,
    JobCardMint,
    JobCardLavender,
    JobCardBlue,
    JobCardPink,
    JobCardYellow,
)
