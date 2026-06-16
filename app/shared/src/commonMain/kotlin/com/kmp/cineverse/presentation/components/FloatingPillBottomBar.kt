package com.kmp.cineverse.presentation.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kmp.cineverse.core.designsystem.NavActiveGreen
import com.kmp.cineverse.core.designsystem.NavActiveLabel
import com.kmp.cineverse.core.designsystem.NavBarBackground
import com.kmp.cineverse.core.designsystem.NavBarBorder
import com.kmp.cineverse.core.designsystem.NavInactiveCircle
import com.kmp.cineverse.presentation.navigation.MobileNavTab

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
                val label = tab.label()
                val selected = selectedTab == tab
                if (selected) {
                    ActivePillNavItem(
                        label = label,
                        onClick = { onTabSelected(tab) },
                    ) {
                        TabIcon(tab = tab, tint = Color.White, filled = true)
                    }
                } else {
                    InactiveCircleNavItem(onClick = { onTabSelected(tab) }) {
                        TabIcon(tab = tab, tint = Color.White, filled = false)
                    }
                }
            }
        }
    }
}

@Composable
private fun ActivePillNavItem(
    label: String,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium,
                ),
            )
            .height(48.dp)
            .clip(RoundedCornerShape(50))
            .background(Color.White)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(start = 6.dp, end = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(NavActiveGreen),
            contentAlignment = Alignment.Center,
        ) {
            Box(modifier = Modifier.size(20.dp), contentAlignment = Alignment.Center) {
                icon()
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = NavActiveLabel,
        )
    }
}

@Composable
private fun InactiveCircleNavItem(
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(NavInactiveCircle)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(modifier = Modifier.size(22.dp), contentAlignment = Alignment.Center) {
            icon()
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
