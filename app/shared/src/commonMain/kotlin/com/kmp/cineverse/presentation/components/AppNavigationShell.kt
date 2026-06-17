package com.kmp.cineverse.presentation.components

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDp
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kmp.cineverse.core.designsystem.AccentGradient
import com.kmp.cineverse.core.designsystem.AccentPurple
import com.kmp.cineverse.core.designsystem.AccentPurpleLight
import com.kmp.cineverse.core.designsystem.BackgroundDark
import com.kmp.cineverse.core.designsystem.BackgroundElevated
import com.kmp.cineverse.core.designsystem.GlassBorder
import com.kmp.cineverse.core.designsystem.GlassPurple
import com.kmp.cineverse.core.designsystem.GlassWhite
import com.kmp.cineverse.core.designsystem.SurfacePurple
import com.kmp.cineverse.core.designsystem.TextMuted
import com.kmp.cineverse.core.designsystem.TextPrimary
import com.kmp.cineverse.core.designsystem.TextSecondary
import com.kmp.cineverse.isWideLayoutPlatform
import com.kmp.cineverse.presentation.navigation.AppSection
import com.kmp.cineverse.presentation.navigation.MobileNavTab
import com.kmp.cineverse.presentation.navigation.toAppSection

private val SidebarExpandedWidth = 252.dp
private val SidebarCollapsedWidth = 72.dp

private fun sidebarWidthSpec(expanding: Boolean) = spring<Dp>(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = if (expanding) Spring.StiffnessLow else Spring.StiffnessMedium,
)

private fun sidebarMotionSpec(expanding: Boolean) = spring<Float>(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = if (expanding) Spring.StiffnessMediumLow else Spring.StiffnessMedium,
)

private val SidebarColorSpring = spring<Color>(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = Spring.StiffnessMediumLow,
)

@Composable
fun AppNavigationShell(
    selectedSection: AppSection,
    onSectionSelected: (AppSection) -> Unit,
    showBottomBar: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    if (isWideLayoutPlatform) {
        var sidebarExpanded by remember { mutableStateOf(true) }
        val sidebarTransition = updateTransition(sidebarExpanded, label = "sidebar")

        val sidebarWidth by sidebarTransition.animateDp(
            transitionSpec = { sidebarWidthSpec(expanding = targetState) },
            label = "sidebarWidth",
        ) { expanded ->
            if (expanded) SidebarExpandedWidth else SidebarCollapsedWidth
        }

        Row(modifier = modifier.fillMaxSize().background(BackgroundDark)) {
            NavigationSidebar(
                selectedSection = selectedSection,
                onSectionSelected = onSectionSelected,
                sidebarTransition = sidebarTransition,
                onToggleExpanded = { sidebarExpanded = !sidebarExpanded },
                modifier = Modifier
                    .width(sidebarWidth)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(0.dp))
                    .statusBarsPadding(),
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .drawBehind {
                        drawLine(
                            color = Color(0x33FFFFFF),
                            start = Offset(0f, 0f),
                            end = Offset(0f, size.height),
                            strokeWidth = 1.dp.toPx(),
                        )
                    },
            ) {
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
    sidebarTransition: androidx.compose.animation.core.Transition<Boolean>,
    onToggleExpanded: () -> Unit,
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

    val horizontalPadding by sidebarTransition.animateDp(
        transitionSpec = { sidebarWidthSpec(expanding = targetState) },
        label = "sidebarPadding",
    ) { isExpanded ->
        if (isExpanded) 14.dp else 10.dp
    }

    val expandedFraction by sidebarTransition.animateFloat(
        transitionSpec = { sidebarMotionSpec(expanding = targetState) },
        label = "expandedFraction",
    ) { isExpanded ->
        if (isExpanded) 1f else 0f
    }

    Box(
        modifier = modifier
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1E1833),
                        BackgroundElevated,
                        BackgroundDark,
                    ),
                ),
            )
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            AccentPurple.copy(alpha = 0.22f),
                            Color.Transparent,
                        ),
                        center = Offset(size.width * 0.2f, size.height * 0.08f),
                        radius = size.width * 1.1f,
                    ),
                    radius = size.width * 1.1f,
                    center = Offset(size.width * 0.2f, size.height * 0.08f),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            AccentPurpleLight.copy(alpha = 0.12f),
                            Color.Transparent,
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.95f),
                        radius = size.width * 0.9f,
                    ),
                    radius = size.width * 0.9f,
                    center = Offset(size.width * 0.5f, size.height * 0.95f),
                )
            },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = horizontalPadding, vertical = 18.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            SidebarHeader(
                sidebarTransition = sidebarTransition,
                onToggleExpanded = onToggleExpanded,
            )

            Spacer(modifier = Modifier.height(18.dp))

            SidebarSectionLabel(sidebarTransition = sidebarTransition)

            Spacer(modifier = Modifier.height(10.dp))

            sections.forEach { (section, label) ->
                SidebarItem(
                    section = section,
                    label = label,
                    selected = selectedSection == section,
                    expandedFraction = expandedFraction,
                    sidebarTransition = sidebarTransition,
                    onClick = { onSectionSelected(section) },
                )
                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }
}

@Composable
private fun SidebarSectionLabel(
    sidebarTransition: androidx.compose.animation.core.Transition<Boolean>,
) {
    val labelAlpha by sidebarTransition.animateFloat(
        transitionSpec = { sidebarMotionSpec(expanding = targetState) },
        label = "sectionLabelAlpha",
    ) { expanded -> if (expanded) 1f else 0f }

    val labelHeight by sidebarTransition.animateDp(
        transitionSpec = { sidebarWidthSpec(expanding = targetState) },
        label = "sectionLabelHeight",
    ) { expanded -> if (expanded) 18.dp else 0.dp }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(labelHeight)
            .graphicsLayer { alpha = labelAlpha },
    ) {
        Text(
            text = "MENU",
            style = MaterialTheme.typography.labelSmall.copy(
                letterSpacing = 1.6.sp,
                fontWeight = FontWeight.SemiBold,
            ),
            color = TextMuted,
            modifier = Modifier.padding(start = 6.dp),
        )
    }
}

@Composable
private fun SidebarHeader(
    sidebarTransition: androidx.compose.animation.core.Transition<Boolean>,
    onToggleExpanded: () -> Unit,
) {
    val brandAlpha by sidebarTransition.animateFloat(
        transitionSpec = { sidebarMotionSpec(expanding = targetState) },
        label = "brandAlpha",
    ) { isExpanded -> if (isExpanded) 1f else 0f }

    val brandOffset by sidebarTransition.animateFloat(
        transitionSpec = { sidebarMotionSpec(expanding = targetState) },
        label = "brandOffset",
    ) { isExpanded -> if (isExpanded) 0f else -12f }

    val menuRotation by sidebarTransition.animateFloat(
        transitionSpec = { sidebarMotionSpec(expanding = targetState) },
        label = "menuRotation",
    ) { isExpanded -> if (isExpanded) 0f else 90f }

    val expandedFraction by sidebarTransition.animateFloat(
        transitionSpec = { sidebarMotionSpec(expanding = targetState) },
        label = "headerExpandedFraction",
    ) { isExpanded -> if (isExpanded) 1f else 0f }

    val menuInteraction = remember { MutableInteractionSource() }
    val menuPressed by menuInteraction.collectIsPressedAsState()
    val density = LocalDensity.current

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
    ) {
        val menuShiftPx = with(density) {
            ((maxWidth - 42.dp) / 2 * expandedFraction).toPx()
        }

        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .graphicsLayer {
                    alpha = brandAlpha
                    translationX = brandOffset
                },
        ) {
            Text(
                text = "CineVerse",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    brush = Brush.horizontalGradient(
                        colors = listOf(AccentPurpleLight, AccentPurple),
                    ),
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "Studio",
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary,
                modifier = Modifier.padding(top = 2.dp),
            )
        }

        SidebarMenuButton(
            menuRotation = menuRotation,
            menuPressed = menuPressed,
            menuInteraction = menuInteraction,
            onToggleExpanded = onToggleExpanded,
            modifier = Modifier
                .align(Alignment.Center)
                .graphicsLayer { translationX = menuShiftPx },
        )
    }
}

@Composable
private fun SidebarMenuButton(
    menuRotation: Float,
    menuPressed: Boolean,
    menuInteraction: MutableInteractionSource,
    onToggleExpanded: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(42.dp)
            .graphicsLayer { rotationZ = menuRotation }
            .clip(RoundedCornerShape(14.dp))
            .then(
                if (menuPressed) {
                    Modifier.background(GlassPurple, RoundedCornerShape(14.dp))
                } else {
                    Modifier.background(
                        Brush.linearGradient(
                            colors = listOf(SurfacePurple, BackgroundElevated),
                        ),
                        RoundedCornerShape(14.dp),
                    )
                },
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        AccentPurple.copy(alpha = 0.55f),
                        GlassBorder,
                    ),
                ),
                shape = RoundedCornerShape(14.dp),
            )
            .clickable(
                interactionSource = menuInteraction,
                indication = null,
                onClick = onToggleExpanded,
            ),
        contentAlignment = Alignment.Center,
    ) {
        MenuIcon(tint = TextPrimary, size = 20.dp)
    }
}

@Composable
private fun SidebarItem(
    section: AppSection,
    label: String,
    selected: Boolean,
    expandedFraction: Float,
    sidebarTransition: androidx.compose.animation.core.Transition<Boolean>,
    onClick: () -> Unit,
) {
    val itemTransition = updateTransition(selected, label = "sidebarItem-$label")
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val labelAlpha by sidebarTransition.animateFloat(
        transitionSpec = { sidebarMotionSpec(expanding = targetState) },
        label = "itemLabelAlpha",
    ) { isExpanded -> if (isExpanded) 1f else 0f }

    val labelOffset by sidebarTransition.animateFloat(
        transitionSpec = { sidebarMotionSpec(expanding = targetState) },
        label = "itemLabelOffset",
    ) { isExpanded -> if (isExpanded) 0f else -6f }

    val itemVerticalPadding by sidebarTransition.animateDp(
        transitionSpec = { sidebarWidthSpec(expanding = targetState) },
        label = "itemVerticalPadding",
    ) { isExpanded -> if (isExpanded) 8.dp else 6.dp }

    val selectionAlpha by itemTransition.animateFloat(
        transitionSpec = { sidebarMotionSpec(expanding = true) },
        label = "selectionAlpha",
    ) { isSelected -> if (isSelected) 1f else 0f }

    val rowHighlightAlpha = selectionAlpha * expandedFraction
    val iconHighlightAlpha = selectionAlpha

    val iconTint by itemTransition.animateColor(
        transitionSpec = { SidebarColorSpring },
        label = "iconTint",
    ) { isSelected ->
        if (isSelected) Color.White else TextMuted
    }

    val iconScale by itemTransition.animateFloat(
        transitionSpec = {
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium,
            )
        },
        label = "iconScale",
    ) { isSelected -> if (isSelected) 1.06f else 1f }

    val isCollapsed = expandedFraction < 0.12f

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = if (isCollapsed) Alignment.Center else Alignment.CenterStart,
    ) {
        if (rowHighlightAlpha > 0.01f) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer { alpha = rowHighlightAlpha }
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                AccentPurple.copy(alpha = 0.36f),
                                AccentPurple.copy(alpha = 0.14f),
                                Color.Transparent,
                            ),
                        ),
                        RoundedCornerShape(14.dp),
                    ),
            )

            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 2.dp)
                    .width(3.dp)
                    .height(26.dp)
                    .graphicsLayer { alpha = rowHighlightAlpha }
                    .clip(RoundedCornerShape(2.dp))
                    .background(AccentGradient),
            )
        }

        if (!selected && pressed) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(GlassWhite.copy(alpha = 0.35f), RoundedCornerShape(14.dp)),
            )
        }

        Row(
            modifier = Modifier
                .then(
                    if (isCollapsed) {
                        Modifier
                    } else {
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp)
                    },
                )
                .padding(vertical = itemVerticalPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = if (isCollapsed) Arrangement.Center else Arrangement.Start,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .graphicsLayer {
                        scaleX = iconScale
                        scaleY = iconScale
                    }
                    .clip(RoundedCornerShape(12.dp))
                    .then(
                        if (selected) {
                            Modifier.background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        AccentPurple.copy(alpha = 0.9f * iconHighlightAlpha),
                                        AccentPurpleLight.copy(alpha = 0.7f * iconHighlightAlpha),
                                    ),
                                ),
                            )
                        } else {
                            Modifier
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                SidebarSectionIcon(
                    section = section,
                    tint = iconTint,
                    filled = selected,
                )
            }

            if (labelAlpha > 0.01f) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (selected) TextPrimary else TextSecondary,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Clip,
                    modifier = Modifier
                        .padding(start = 12.dp)
                        .weight(1f, fill = false)
                        .graphicsLayer {
                            alpha = labelAlpha
                            translationX = labelOffset
                        },
                )
            }
        }
    }
}

@Composable
private fun SidebarSectionIcon(
    section: AppSection,
    tint: Color,
    filled: Boolean,
    size: Dp = 20.dp,
) {
    when (section) {
        AppSection.Movies -> HomeIcon(tint = tint, filled = filled, size = size)
        AppSection.Users -> ProfileIcon(tint = tint, filled = filled, size = size)
        AppSection.Todos -> JobsListIcon(tint = tint, filled = filled, size = size)
        AppSection.Products -> ProductsIcon(tint = tint, filled = filled, size = size)
        AppSection.Carts -> ProductsIcon(tint = tint, filled = filled, size = size)
        AppSection.Photos -> DiscoverIcon(tint = tint, filled = filled, size = size)
        AppSection.Jobs -> JobsListIcon(tint = tint, filled = filled, size = size)
        AppSection.Blogs -> BellIcon(tint = tint, filled = filled, size = size)
        AppSection.GlobalSearch -> SearchIcon(tint = tint, size = size)
        AppSection.Explore -> DiscoverIcon(tint = tint, filled = filled, size = size)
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
