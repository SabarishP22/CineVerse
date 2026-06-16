package com.kmp.cineverse.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.kmp.cineverse.core.designsystem.AccentPurple
import com.kmp.cineverse.core.designsystem.GlassBorder
import com.kmp.cineverse.core.designsystem.GlassWhite
import com.kmp.cineverse.core.designsystem.TextMuted
import com.kmp.cineverse.core.designsystem.TextPrimary

enum class BottomNavTab {
    Home,
    Discover,
    Saved,
    Profile,
}

@Composable
fun GlassBottomBar(
    selectedTab: BottomNavTab,
    onTabSelected: (BottomNavTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color(0x800F0C1D),
                        Color(0xF00F0C1D),
                    ),
                ),
            )
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 12.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(GlassWhite)
                .border(1.dp, GlassBorder, RoundedCornerShape(28.dp))
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BottomNavItem(
                label = "Home",
                selected = selectedTab == BottomNavTab.Home,
                onClick = { onTabSelected(BottomNavTab.Home) },
            ) { tint, filled ->
                HomeIcon(tint = tint, filled = filled)
            }
            BottomNavItem(
                label = "Discover",
                selected = selectedTab == BottomNavTab.Discover,
                onClick = { onTabSelected(BottomNavTab.Discover) },
            ) { tint, filled ->
                DiscoverIcon(tint = tint, filled = filled)
            }
            BottomNavItem(
                label = "Saved",
                selected = selectedTab == BottomNavTab.Saved,
                onClick = { onTabSelected(BottomNavTab.Saved) },
            ) { tint, filled ->
                SavedIcon(tint = tint, filled = filled)
            }
            BottomNavItem(
                label = "Profile",
                selected = selectedTab == BottomNavTab.Profile,
                onClick = { onTabSelected(BottomNavTab.Profile) },
            ) { tint, filled ->
                ProfileIcon(tint = tint, filled = filled)
            }
        }
    }
}

@Composable
private fun BottomNavItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    icon: @Composable (tint: Color, filled: Boolean) -> Unit,
) {
    val tint by animateColorAsState(
        targetValue = if (selected) TextPrimary else TextMuted,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "navTint",
    )
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.08f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 400f),
        label = "navScale",
    )
    val interactionSource = remember { MutableInteractionSource() }

    Column(
        modifier = Modifier
            .scale(scale)
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 14.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier.size(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            icon(tint, selected)
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) AccentPurple else TextMuted,
        )
    }
}
