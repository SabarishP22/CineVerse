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

private val SidebarWidthSpring = spring<Dp>(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = Spring.StiffnessLow,
)

private val SidebarMotionSpring = spring<Float>(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = Spring.StiffnessMediumLow,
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
            transitionSpec = { SidebarWidthSpring },
            label = "sidebarWidth",
        ) { expanded ->
            if (expanded) SidebarExpandedWidth else SidebarCollapsedWidth
        }

        Row(modifier = modifier.fillMaxSize().background(BackgroundDark)) {
            NavigationSidebar(
                selectedSection = selectedSection,
                onSectionSelected = onSectionSelected,
                expanded = sidebarExpanded,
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
    expanded: Boolean,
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
        transitionSpec = { SidebarWidthSpring },
        label = "sidebarPadding",
    ) { isExpanded ->
        if (isExpanded) 14.dp else 10.dp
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
                expanded = expanded,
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
        transitionSpec = { SidebarMotionSpring },
        label = "sectionLabelAlpha",
    ) { expanded -> if (expanded) 1f else 0f }

    val labelHeight by sidebarTransition.animateDp(
        transitionSpec = { SidebarWidthSpring },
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
    expanded: Boolean,
    sidebarTransition: androidx.compose.animation.core.Transition<Boolean>,
    onToggleExpanded: () -> Unit,
) {
    val brandAlpha by sidebarTransition.animateFloat(
        transitionSpec = { SidebarMotionSpring },
        label = "brandAlpha",
    ) { isExpanded -> if (isExpanded) 1f else 0f }

    val brandOffset by sidebarTransition.animateFloat(
        transitionSpec = { SidebarMotionSpring },
        label = "brandOffset",
    ) { isExpanded -> if (isExpanded) 0f else -10f }

    val menuRotation by sidebarTransition.animateFloat(
        transitionSpec = { SidebarMotionSpring },
        label = "menuRotation",
    ) { isExpanded -> if (isExpanded) 0f else 90f }

    val menuInteraction = remember { MutableInteractionSource() }
    val menuPressed by menuInteraction.collectIsPressedAsState()

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (expanded) Arrangement.SpaceBetween else Arrangement.Center,
    ) {
        Column(
            modifier = Modifier
                .weight(1f, fill = false)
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

        if (expanded) {
            Spacer(modifier = Modifier.width(8.dp))
        }

        Box(
            modifier = Modifier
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
}

@Composable
private fun SidebarItem(
    section: AppSection,
    label: String,
    selected: Boolean,
    sidebarTransition: androidx.compose.animation.core.Transition<Boolean>,
    onClick: () -> Unit,
) {
    val itemTransition = updateTransition(selected, label = "sidebarItem-$label")
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val labelAlpha by sidebarTransition.animateFloat(
        transitionSpec = { SidebarMotionSpring },
        label = "itemLabelAlpha",
    ) { isExpanded -> if (isExpanded) 1f else 0f }

    val labelOffset by sidebarTransition.animateFloat(
        transitionSpec = { SidebarMotionSpring },
        label = "itemLabelOffset",
    ) { isExpanded -> if (isExpanded) 0f else -8f }

    val labelSpacing by sidebarTransition.animateDp(
        transitionSpec = { SidebarWidthSpring },
        label = "itemLabelSpacing",
    ) { isExpanded -> if (isExpanded) 12.dp else 0.dp }

    val itemHorizontalPadding by sidebarTransition.animateDp(
        transitionSpec = { SidebarWidthSpring },
        label = "itemHorizontalPadding",
    ) { isExpanded -> if (isExpanded) 12.dp else 0.dp }

    val itemVerticalPadding by sidebarTransition.animateDp(
        transitionSpec = { SidebarWidthSpring },
        label = "itemVerticalPadding",
    ) { isExpanded -> if (isExpanded) 11.dp else 10.dp }

    val selectionAlpha by itemTransition.animateFloat(
        transitionSpec = { SidebarMotionSpring },
        label = "selectionAlpha",
    ) { isSelected -> if (isSelected) 1f else 0f }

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
    ) { isSelected -> if (isSelected) 1.08f else 1f }

    val pressedOverlay = when {
        selected -> Color.Transparent
        pressed -> GlassWhite.copy(alpha = 0.45f)
        else -> Color.Transparent
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer { alpha = selectionAlpha }
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            AccentPurple.copy(alpha = 0.38f),
                            AccentPurple.copy(alpha = 0.16f),
                            Color.Transparent,
                        ),
                    ),
                    RoundedCornerShape(14.dp),
                ),
        )

        Box(
            modifier = Modifier
                .matchParentSize()
                .background(pressedOverlay, RoundedCornerShape(14.dp)),
        )

        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 2.dp)
                .width(3.dp)
                .height(28.dp)
                .graphicsLayer { alpha = selectionAlpha }
                .clip(RoundedCornerShape(2.dp))
                .background(AccentGradient),
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = itemHorizontalPadding,
                    vertical = itemVerticalPadding,
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = if (labelAlpha > 0.5f) Arrangement.Start else Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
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
                                        AccentPurple.copy(alpha = 0.85f),
                                        AccentPurpleLight.copy(alpha = 0.65f),
                                    ),
                                ),
                            )
                        } else {
                            Modifier.background(Color.Transparent)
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

            if (labelSpacing > 0.dp) {
                Spacer(modifier = Modifier.width(labelSpacing))
            }

            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = if (selected) TextPrimary else TextSecondary,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Clip,
                modifier = Modifier
                    .weight(1f, fill = false)
                    .graphicsLayer {
                        alpha = labelAlpha
                        translationX = labelOffset
                    },
            )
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
