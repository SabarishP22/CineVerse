package com.kmp.cineverse.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.kmp.cineverse.core.designsystem.AccentPurple
import com.kmp.cineverse.core.designsystem.BackgroundDark
import com.kmp.cineverse.core.designsystem.GlassBorder
import com.kmp.cineverse.core.designsystem.GlassWhite
import com.kmp.cineverse.core.designsystem.TextMuted
import com.kmp.cineverse.core.designsystem.TextPrimary
import com.kmp.cineverse.isWideLayoutPlatform
import com.kmp.cineverse.presentation.navigation.AppSection
import com.kmp.cineverse.presentation.navigation.MobileNavTab
import com.kmp.cineverse.presentation.navigation.toAppSection

@Composable
fun AppNavigationShell(
    selectedSection: AppSection,
    onSectionSelected: (AppSection) -> Unit,
    showBottomBar: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    if (isWideLayoutPlatform) {
        Row(modifier = modifier.fillMaxSize().background(BackgroundDark)) {
            NavigationSidebar(
                selectedSection = selectedSection,
                onSectionSelected = onSectionSelected,
                modifier = Modifier
                    .width(240.dp)
                    .fillMaxHeight()
                    .statusBarsPadding(),
            )
            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                content()
            }
        }
    } else {
        Box(modifier = modifier.fillMaxSize().background(BackgroundDark)) {
            content()
            if (showBottomBar) {
                PlatformBottomBar(
                    selectedTab = selectedSection.toMobileTab(),
                    onTabSelected = { onSectionSelected(it.toAppSection()) },
                    modifier = Modifier.align(Alignment.BottomCenter),
                )
            }
        }
    }
}

private fun AppSection.toMobileTab(): MobileNavTab = when (this) {
    AppSection.Movies -> MobileNavTab.Movies
    AppSection.Products -> MobileNavTab.Products
    AppSection.Jobs -> MobileNavTab.Jobs
    AppSection.GlobalSearch -> MobileNavTab.Profile
    AppSection.Explore,
    AppSection.Users,
    AppSection.Todos,
    AppSection.Carts,
    AppSection.Photos,
    AppSection.Games,
    AppSection.Blogs,
    -> MobileNavTab.Explore
}

@Composable
private fun NavigationSidebar(
    selectedSection: AppSection,
    onSectionSelected: (AppSection) -> Unit,
    modifier: Modifier = Modifier,
) {
    val sections = listOf(
        AppSection.Movies to "Movies",
        AppSection.Users to "Users",
        AppSection.Todos to "Todos",
        AppSection.Products to "Products",
        AppSection.Carts to "Carts",
        AppSection.Photos to "Photos",
        AppSection.Jobs to "Jobs",
        AppSection.Games to "Games",
        AppSection.Blogs to "Blogs",
        AppSection.GlobalSearch to "Search",
    )

    Column(
        modifier = modifier
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF1A1528), BackgroundDark),
                ),
            )
            .border(1.dp, GlassBorder, RoundedCornerShape(0.dp))
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
    ) {
        Text(
            text = "CineVerse",
            style = MaterialTheme.typography.headlineMedium,
            color = AccentPurple,
            modifier = Modifier.padding(vertical = 16.dp),
        )
        sections.forEach { (section, label) ->
            SidebarItem(
                label = label,
                selected = selectedSection == section,
                onClick = { onSectionSelected(section) },
            )
        }
    }
}

@Composable
private fun SidebarItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) AccentPurple.copy(alpha = 0.2f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(if (selected) AccentPurple else TextMuted),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = if (selected) TextPrimary else TextMuted,
        )
    }
}

@Composable
fun PlatformBottomBar(
    selectedTab: MobileNavTab,
    onTabSelected: (MobileNavTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color.Transparent, Color(0x800F0C1D), Color(0xF00F0C1D)),
                ),
            )
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(GlassWhite)
                .border(1.dp, GlassBorder, RoundedCornerShape(28.dp))
                .padding(horizontal = 4.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            MobileNavTab.entries.forEach { tab ->
                val label = when (tab) {
                    MobileNavTab.Movies -> "Movies"
                    MobileNavTab.Products -> "Products"
                    MobileNavTab.Explore -> "Explore"
                    MobileNavTab.Jobs -> "Jobs"
                    MobileNavTab.Profile -> "Profile"
                }
                ShellBottomNavItem(
                    label = label,
                    selected = selectedTab == tab,
                    onClick = { onTabSelected(tab) },
                ) { tint, filled ->
                    when (tab) {
                        MobileNavTab.Movies -> HomeIcon(tint = tint, filled = filled)
                        MobileNavTab.Products -> DiscoverIcon(tint = tint, filled = filled)
                        MobileNavTab.Explore -> SavedIcon(tint = tint, filled = filled)
                        MobileNavTab.Jobs -> DiscoverIcon(tint = tint, filled = filled)
                        MobileNavTab.Profile -> ProfileIcon(tint = tint, filled = filled)
                    }
                }
            }
        }
    }
}

@Composable
private fun ShellBottomNavItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    icon: @Composable (tint: ComposeColor, filled: Boolean) -> Unit,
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
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(modifier = Modifier.size(24.dp), contentAlignment = Alignment.Center) {
            icon(tint, selected)
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) AccentPurple else TextMuted,
        )
    }
}
