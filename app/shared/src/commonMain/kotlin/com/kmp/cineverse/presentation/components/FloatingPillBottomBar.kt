package com.kmp.cineverse.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColor
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDp
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.kmp.cineverse.core.designsystem.AccentPurple
import com.kmp.cineverse.core.designsystem.BackgroundDark
import com.kmp.cineverse.core.designsystem.BackgroundElevated
import com.kmp.cineverse.core.designsystem.NavActiveGreen
import com.kmp.cineverse.core.designsystem.NavActiveLabel
import com.kmp.cineverse.core.designsystem.NavInactiveCircle
import com.kmp.cineverse.presentation.navigation.MobileNavTab

private val NavFloatSpring = spring<Float>(
    dampingRatio = Spring.DampingRatioLowBouncy,
    stiffness = Spring.StiffnessMediumLow,
)

private val NavColorSpring = spring<Color>(
    dampingRatio = Spring.DampingRatioLowBouncy,
    stiffness = Spring.StiffnessMediumLow,
)

private val NavLayoutSpring = spring<Dp>(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = Spring.StiffnessMediumLow,
)

private val NavContentSizeSpring = spring<IntSize>(
    dampingRatio = Spring.DampingRatioLowBouncy,
    stiffness = Spring.StiffnessMediumLow,
)

private val BottomBarHeight = 72.dp
private val BottomBarVerticalPadding = 24.dp
private val BottomBarFadeHeight = 52.dp

@Composable
fun FloatingPillBottomBar(
    selectedTab: MobileNavTab,
    onTabSelected: (MobileNavTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.BottomCenter,
    ) {
        BottomBarFrostedBackdrop(
            modifier = Modifier
                .fillMaxWidth()
                .height(
                    BottomBarFadeHeight +
                        BottomBarVerticalPadding * 2 +
                        BottomBarHeight,
                )
                .align(Alignment.BottomCenter),
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = BottomBarVerticalPadding),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                modifier = Modifier
                    .height(BottomBarHeight)
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xF21E1A30),
                                Color(0xF514101E),
                            ),
                        ),
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0x55FFFFFF),
                                Color(0x22FFFFFF),
                                Color(0x446347EB),
                            ),
                        ),
                        shape = RoundedCornerShape(50),
                    )
                    .drawBehind {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    AccentPurple.copy(alpha = 0.14f),
                                    Color.Transparent,
                                ),
                                center = Offset(size.width * 0.5f, size.height * 1.1f),
                                radius = size.width * 0.55f,
                            ),
                            radius = size.width * 0.55f,
                            center = Offset(size.width * 0.5f, size.height * 1.1f),
                        )
                    }
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MobileNavTab.entries.forEach { tab ->
                    MorphingNavItem(
                        label = tab.label(),
                        selected = selectedTab == tab,
                        onClick = { onTabSelected(tab) },
                        tab = tab,
                    )
                }
            }
        }
    }
}

@Composable
private fun BottomBarFrostedBackdrop(modifier: Modifier = Modifier) {
    Box(modifier = modifier.bottomBarBackdropBlur()) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color.Transparent,
                            0.18f to BackgroundDark.copy(alpha = 0.06f),
                            0.38f to BackgroundDark.copy(alpha = 0.22f),
                            0.58f to BackgroundDark.copy(alpha = 0.48f),
                            0.76f to BackgroundDark.copy(alpha = 0.72f),
                            0.9f to BackgroundDark.copy(alpha = 0.88f),
                            1.0f to BackgroundDark.copy(alpha = 0.96f),
                        ),
                    ),
                ),
        )

        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color.Transparent,
                            0.55f to Color.Transparent,
                            0.78f to AccentPurple.copy(alpha = 0.06f),
                            1.0f to AccentPurple.copy(alpha = 0.14f),
                        ),
                    ),
                ),
        )

        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color.Transparent,
                            0.7f to Color.Transparent,
                            0.88f to BackgroundElevated.copy(alpha = 0.35f),
                            1.0f to BackgroundDark.copy(alpha = 0.82f),
                        ),
                    ),
                ),
        )
    }
}

@Composable
private fun MorphingNavItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    tab: MobileNavTab,
) {
    val transition = updateTransition(targetState = selected, label = "navItem")
    val interactionSource = remember { MutableInteractionSource() }

    val containerColor by transition.animateColor(
        transitionSpec = { NavColorSpring },
        label = "containerColor",
    ) { active ->
        if (active) Color.White else NavInactiveCircle.copy(alpha = 0.85f)
    }

    val iconContainerSize by transition.animateDp(
        transitionSpec = { NavLayoutSpring },
        label = "iconSize",
    ) { active ->
        if (active) 40.dp else 54.dp
    }

    val iconBgColor by transition.animateColor(
        transitionSpec = { NavColorSpring },
        label = "iconBgColor",
    ) { active ->
        if (active) NavActiveGreen else Color(0xFF2E2A3D)
    }

    val startPadding by transition.animateDp(
        transitionSpec = { NavLayoutSpring },
        label = "startPadding",
    ) { active ->
        if (active) 6.dp else 0.dp
    }

    val endPadding by transition.animateDp(
        transitionSpec = { NavLayoutSpring },
        label = "endPadding",
    ) { active ->
        if (active) 18.dp else 0.dp
    }

    val iconScale by transition.animateFloat(
        transitionSpec = {
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessHigh,
            )
        },
        label = "iconScale",
    ) { active ->
        if (active) 1f else 0.92f
    }

    val labelSpacing by transition.animateDp(
        transitionSpec = { NavLayoutSpring },
        label = "labelSpacing",
    ) { active ->
        if (active) 12.dp else 0.dp
    }

    Row(
        modifier = Modifier
            .animateContentSize(animationSpec = NavContentSizeSpring)
            .defaultMinSize(minWidth = 54.dp)
            .height(54.dp)
            .clip(RoundedCornerShape(50))
            .background(containerColor)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .padding(
                start = startPadding.coerceAtLeast(0.dp),
                end = endPadding.coerceAtLeast(0.dp),
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(labelSpacing.coerceAtLeast(0.dp)),
    ) {
        Box(
            modifier = Modifier
                .size(iconContainerSize.coerceAtLeast(0.dp))
                .clip(CircleShape)
                .background(iconBgColor),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .graphicsLayer {
                        scaleX = iconScale
                        scaleY = iconScale
                    },
                contentAlignment = Alignment.Center,
            ) {
                TabIcon(tab = tab, tint = Color.White, filled = selected)
            }
        }

        AnimatedVisibility(
            visible = selected,
            enter = fadeIn(NavFloatSpring) + expandHorizontally(NavContentSizeSpring),
            exit = fadeOut(NavFloatSpring) + shrinkHorizontally(NavContentSizeSpring),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = NavActiveLabel,
            )
        }
    }
}

@Composable
private fun TabIcon(
    tab: MobileNavTab,
    tint: Color,
    filled: Boolean,
) {
    when (tab) {
        MobileNavTab.Movies -> HomeIcon(tint = tint, filled = filled, size = 22.dp)
        MobileNavTab.Products -> ProductsIcon(tint = tint, filled = filled, size = 22.dp)
        MobileNavTab.Explore -> BellIcon(tint = tint, filled = filled, size = 22.dp)
        MobileNavTab.Jobs -> JobsListIcon(tint = tint, filled = filled, size = 22.dp)
        MobileNavTab.Profile -> SearchIcon(tint = tint, size = 22.dp)
    }
}

private fun MobileNavTab.label(): String = when (this) {
    MobileNavTab.Movies -> "Home"
    MobileNavTab.Products -> "Shop"
    MobileNavTab.Explore -> "Explore"
    MobileNavTab.Jobs -> "Jobs"
    MobileNavTab.Profile -> "Search"
}
