package com.kmp.cineverse.presentation.explore

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kmp.cineverse.core.designsystem.AccentPurple
import com.kmp.cineverse.core.designsystem.AccentPurpleLight
import com.kmp.cineverse.core.designsystem.BackgroundDark
import com.kmp.cineverse.core.designsystem.CardDark
import com.kmp.cineverse.core.designsystem.GlassBorder
import com.kmp.cineverse.core.designsystem.SurfacePurple
import com.kmp.cineverse.core.designsystem.TextMuted
import com.kmp.cineverse.core.designsystem.TextPrimary
import com.kmp.cineverse.core.designsystem.TextSecondary
import com.kmp.cineverse.isWideLayoutPlatform
import com.kmp.cineverse.presentation.components.DiscoverIcon
import com.kmp.cineverse.presentation.components.EllipsisText
import com.kmp.cineverse.presentation.components.PlayIcon
import com.kmp.cineverse.presentation.components.ProductsIcon
import com.kmp.cineverse.presentation.components.ProfileIcon
import com.kmp.cineverse.presentation.components.SearchIcon
import com.kmp.cineverse.presentation.components.screenTopHorizontalInsets
import com.kmp.cineverse.presentation.navigation.AppSection

private val exploreCardShape = RoundedCornerShape(20.dp)
private val exploreFeaturedShape = RoundedCornerShape(24.dp)

private data class ExploreModule(
    val section: AppSection,
    val title: String,
    val subtitle: String,
    val emoji: String,
    val gradient: Brush,
    val glowColor: Color,
)

@Composable
fun ExploreScreen(
    onSectionSelected: (AppSection) -> Unit,
    onMovieSearchClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val columns = if (isWideLayoutPlatform) 3 else 2
    val modules = listOf(
        ExploreModule(
            section = AppSection.Users,
            title = "Users",
            subtitle = "Member profiles",
            emoji = "👤",
            gradient = Brush.linearGradient(listOf(Color(0xFF3D4F9F), Color(0xFF6347EB))),
            glowColor = Color(0x406347EB),
        ),
        ExploreModule(
            section = AppSection.Todos,
            title = "Todos",
            subtitle = "Tasks & lists",
            emoji = "✓",
            gradient = Brush.linearGradient(listOf(Color(0xFF1A9B8E), Color(0xFF2BBBAD))),
            glowColor = Color(0x402BBBAD),
        ),
        ExploreModule(
            section = AppSection.Carts,
            title = "Carts",
            subtitle = "Shopping carts",
            emoji = "🛒",
            gradient = Brush.linearGradient(listOf(Color(0xFFC45A1F), Color(0xFFE76F2C))),
            glowColor = Color(0x40E76F2C),
        ),
        ExploreModule(
            section = AppSection.Photos,
            title = "Photos",
            subtitle = "Image gallery",
            emoji = "📷",
            gradient = Brush.linearGradient(listOf(Color(0xFFB5174F), Color(0xFFFF4D6D))),
            glowColor = Color(0x40FF4D6D),
        ),
        ExploreModule(
            section = AppSection.Blogs,
            title = "Blogs",
            subtitle = "Articles & reads",
            emoji = "📰",
            gradient = Brush.linearGradient(listOf(Color(0xFF6B4FEB), Color(0xFF9B7FFF))),
            glowColor = Color(0x408B6FF7),
        ),
        ExploreModule(
            section = AppSection.GlobalSearch,
            title = "Global Search",
            subtitle = "Search everything",
            emoji = "🔍",
            gradient = Brush.linearGradient(listOf(Color(0xFF2563EB), Color(0xFF60A5FA))),
            glowColor = Color(0x403B82F6),
        ),
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF16122A),
                        BackgroundDark,
                        BackgroundDark,
                    ),
                ),
            ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            AccentPurple.copy(alpha = 0.18f),
                            Color.Transparent,
                        ),
                        radius = 500f,
                    ),
                ),
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                bottom = 100.dp,
            ),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item(span = { GridItemSpan(columns) }) {
                ExploreHeader()
            }

            item(span = { GridItemSpan(columns) }) {
                FeaturedDiscoverCard(onClick = onMovieSearchClick)
            }

            item(span = { GridItemSpan(columns) }) {
                Text(
                    text = "All modules",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 8.dp, bottom = 2.dp),
                )
            }

            items(modules, key = { it.section.name }) { module ->
                ExploreModuleCard(
                    module = module,
                    onClick = { onSectionSelected(module.section) },
                )
            }
        }
    }
}

@Composable
private fun ExploreHeader() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .screenTopHorizontalInsets()
            .padding(bottom = 4.dp),
    ) {
        Text(
            text = "Explore",
            style = MaterialTheme.typography.displaySmall,
            color = TextPrimary,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "Discover more content modules",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
private fun FeaturedDiscoverCard(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(128.dp)
            .shadow(
                elevation = 16.dp,
                shape = exploreFeaturedShape,
                clip = false,
                ambientColor = AccentPurple.copy(alpha = 0.35f),
                spotColor = AccentPurple.copy(alpha = 0.5f),
            )
            .clip(exploreFeaturedShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        AccentPurple,
                        AccentPurpleLight,
                        Color(0xFF9B7FFF),
                    ),
                ),
            )
            .border(1.dp, Color.White.copy(alpha = 0.12f), exploreFeaturedShape)
            .clickable(onClick = onClick)
            .padding(20.dp),
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(120.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.14f),
                            Color.Transparent,
                        ),
                    ),
                    CircleShape,
                ),
        )

        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .shadow(8.dp, CircleShape, clip = false)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f))
                    .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                DiscoverIcon(tint = Color.White, size = 28.dp, filled = true)
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Movie Discover",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Search movies with filters & grid",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.82f),
                    modifier = Modifier.padding(top = 4.dp),
                )
            }

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .shadow(6.dp, CircleShape, clip = false)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(1.dp, Color.White.copy(alpha = 0.5f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                PlayIcon(tint = AccentPurple, iconSize = 20.dp)
            }
        }
    }
}

@Composable
private fun ExploreModuleCard(
    module: ExploreModule,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(116.dp)
            .shadow(
                elevation = 10.dp,
                shape = exploreCardShape,
                clip = false,
                ambientColor = Color.Black.copy(alpha = 0.45f),
                spotColor = module.glowColor,
            )
            .clip(exploreCardShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        SurfacePurple,
                        CardDark,
                        Color(0xFF141020),
                    ),
                ),
            )
            .border(1.dp, GlassBorder, exploreCardShape)
            .clickable(onClick = onClick)
            .padding(14.dp),
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(64.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            module.glowColor,
                            Color.Transparent,
                        ),
                    ),
                    CircleShape,
                ),
        )

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .shadow(6.dp, RoundedCornerShape(14.dp), clip = false)
                    .clip(RoundedCornerShape(14.dp))
                    .background(module.gradient)
                    .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center,
            ) {
                when (module.section) {
                    AppSection.Users -> ProfileIcon(tint = Color.White, size = 22.dp, filled = true)
                    AppSection.Carts -> ProductsIcon(tint = Color.White, size = 22.dp, filled = true)
                    AppSection.GlobalSearch -> SearchIcon(tint = Color.White, size = 22.dp)
                    else -> Text(
                        text = module.emoji,
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            }

            Column {
                EllipsisText(
                    text = module.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimary,
                    maxLines = 1,
                )
                EllipsisText(
                    text = module.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                    modifier = Modifier.padding(top = 2.dp),
                    maxLines = 1,
                )
            }
        }
    }
}
