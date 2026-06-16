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
                FloatingPillBottomBar(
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
        AppSection.Blogs to "Blogs",
        AppSection.GlobalSearch to "Global Search",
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
    FloatingPillBottomBar(
        selectedTab = selectedTab,
        onTabSelected = onTabSelected,
        modifier = modifier,
    )
}
