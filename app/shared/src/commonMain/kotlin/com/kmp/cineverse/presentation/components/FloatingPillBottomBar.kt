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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.kmp.cineverse.core.designsystem.NavActiveGreen
import com.kmp.cineverse.core.designsystem.NavActiveLabel
import com.kmp.cineverse.core.designsystem.NavBarBackground
import com.kmp.cineverse.core.designsystem.NavBarBorder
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

@Composable
fun FloatingPillBottomBar(
    selectedTab: MobileNavTab,
    onTabSelected: (MobileNavTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .height(64.dp)
                .clip(RoundedCornerShape(50))
                .background(NavBarBackground)
                .border(1.dp, NavBarBorder, RoundedCornerShape(50))
                .padding(horizontal = 10.dp, vertical = 8.dp),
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
        if (active) Color.White else NavInactiveCircle
    }

    val iconContainerSize by transition.animateDp(
        transitionSpec = { NavLayoutSpring },
        label = "iconSize",
    ) { active ->
        if (active) 36.dp else 48.dp
    }

    val iconBgColor by transition.animateColor(
        transitionSpec = { NavColorSpring },
        label = "iconBgColor",
    ) { active ->
        if (active) NavActiveGreen else NavInactiveCircle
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
            .defaultMinSize(minWidth = 48.dp)
            .height(48.dp)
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
                    .size(20.dp)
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
        MobileNavTab.Movies -> HomeIcon(tint = tint, filled = filled, size = 20.dp)
        MobileNavTab.Products -> ProductsIcon(tint = tint, filled = filled, size = 20.dp)
        MobileNavTab.Explore -> BellIcon(tint = tint, filled = filled, size = 20.dp)
        MobileNavTab.Jobs -> JobsListIcon(tint = tint, filled = filled, size = 20.dp)
        MobileNavTab.Profile -> ProfileIcon(tint = tint, filled = filled, size = 20.dp)
    }
}

private fun MobileNavTab.label(): String = when (this) {
    MobileNavTab.Movies -> "Home"
    MobileNavTab.Products -> "Shop"
    MobileNavTab.Explore -> "Explore"
    MobileNavTab.Jobs -> "Jobs"
    MobileNavTab.Profile -> "Profile"
}
