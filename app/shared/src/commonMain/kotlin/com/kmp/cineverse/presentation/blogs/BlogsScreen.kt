package com.kmp.cineverse.presentation.blogs

import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import com.kmp.cineverse.presentation.components.screenTopHorizontalInsets
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.kmp.cineverse.core.designsystem.AccentPurple
import com.kmp.cineverse.core.designsystem.AccentPurpleLight
import com.kmp.cineverse.core.designsystem.BackgroundDark
import com.kmp.cineverse.core.designsystem.CardDark
import com.kmp.cineverse.core.designsystem.GlassBorder
import com.kmp.cineverse.core.designsystem.RatingGold
import com.kmp.cineverse.core.designsystem.SurfacePurple
import com.kmp.cineverse.core.designsystem.TextMuted
import com.kmp.cineverse.core.designsystem.TextPrimary
import com.kmp.cineverse.core.designsystem.TextSecondary
import com.kmp.cineverse.data.mapper.stripHtml
import com.kmp.cineverse.isWideLayoutPlatform
import com.kmp.cineverse.presentation.components.BackHeader
import com.kmp.cineverse.presentation.components.EmptyState
import com.kmp.cineverse.presentation.components.ErrorState
import com.kmp.cineverse.presentation.components.ListSkeleton
import com.kmp.cineverse.presentation.components.LoadingState
import com.kmp.cineverse.presentation.state.BlogUiModel
import com.kmp.cineverse.presentation.state.ContentDetailUiState
import com.kmp.cineverse.presentation.state.ContentListUiState

@Composable
fun BlogsScreen(
    uiState: BlogsUiState,
    onBlogClick: (String) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDark),
    ) {
        BlogTopBar()
        when (val listState = uiState.listState) {
            ContentListUiState.Loading -> ListSkeleton(itemHeight = 120)
            is ContentListUiState.Error -> ErrorState(listState.message, onRetry)
            is ContentListUiState.Success -> {
                if (uiState.articles.isEmpty() && uiState.featured == null) {
                    EmptyState("No articles", "Check back later.")
                } else if (isWideLayoutPlatform) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(24.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) {
                            uiState.featured?.let { featured ->
                                BlogDashboardHero(featured, onClick = { onBlogClick(featured.id) })
                            }
                        }
                        item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) {
                            BlogMetricsRow(
                                articleCount = uiState.articles.size + 1,
                                avgReadTime = uiState.articles.map { it.readTimeMinutes }.average().toInt().coerceAtLeast(1),
                            )
                        }
                        item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) {
                            UpcomingReadsSection(
                                articles = uiState.articles.take(4),
                                onArticleClick = onBlogClick,
                            )
                        }
                        items(uiState.articles, key = { it.id }) { blog ->
                            BlogDashboardCard(blog, onClick = { onBlogClick(blog.id) })
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        uiState.featured?.let { featured ->
                            item {
                                BlogDashboardHero(featured, onClick = { onBlogClick(featured.id) })
                            }
                        }
                        item {
                            BlogMetricsRow(
                                articleCount = uiState.articles.size + 1,
                                avgReadTime = uiState.articles.map { it.readTimeMinutes }.average().toInt().coerceAtLeast(1),
                            )
                        }
                        item {
                            UpcomingReadsSection(
                                articles = uiState.articles.take(4),
                                onArticleClick = onBlogClick,
                            )
                        }
                        item {
                            Text(
                                text = "Latest Articles",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(top = 8.dp, bottom = 4.dp),
                            )
                        }
                        items(uiState.articles, key = { it.id }) { blog ->
                            BlogDashboardCard(blog, onClick = { onBlogClick(blog.id) })
                        }
                        item { Spacer(modifier = Modifier.height(80.dp)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun BlogTopBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .screenTopHorizontalInsets()
            .padding(bottom = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "PORTLINE",
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "☰",
            style = MaterialTheme.typography.titleLarge,
            color = TextSecondary,
        )
    }
}

@Composable
private fun BlogDashboardHero(blog: BlogUiModel, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (isWideLayoutPlatform) 220.dp else 200.dp)
            .shadow(8.dp, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
    ) {
        AsyncImage(
            model = blog.imageUrl,
            contentDescription = blog.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            BackgroundDark.copy(alpha = 0.92f),
                            BackgroundDark.copy(alpha = 0.6f),
                            Color.Transparent,
                        ),
                    ),
                ),
        )
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Featured Story",
                    style = MaterialTheme.typography.labelMedium,
                    color = RatingGold,
                )
                Text(
                    text = blog.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(24.dp))
                        .background(AccentPurple)
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                ) {
                    Text(
                        text = "Read Article",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
            if (isWideLayoutPlatform) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${blog.readTimeMinutes}m",
                        style = MaterialTheme.typography.displayMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "avg read time",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.7f),
                    )
                }
            }
        }
    }
}

@Composable
private fun BlogMetricsRow(articleCount: Int, avgReadTime: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        BlogMetricCard(
            label = "Article Momentum",
            value = "${(articleCount * 12).coerceAtMost(95)}%",
            description = "Reader engagement across published stories this week.",
            accentColor = AccentPurpleLight,
            modifier = Modifier.weight(1f),
        )
        BlogMetricCard(
            label = "Reading Index",
            value = "${avgReadTime}m",
            description = "Average time readers spend on each article.",
            accentColor = RatingGold,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun BlogMetricCard(
    label: String,
    value: String,
    description: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .shadow(4.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(CardDark)
            .border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = value,
                style = MaterialTheme.typography.displaySmall,
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = " ↑",
                style = MaterialTheme.typography.titleMedium,
                color = accentColor,
            )
        }
        Text(
            text = description,
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            repeat(4) { index ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(if (index == 0) accentColor else SurfacePurple),
                )
            }
        }
    }
}

@Composable
private fun UpcomingReadsSection(
    articles: List<BlogUiModel>,
    onArticleClick: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Upcoming Reads",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "← →",
                style = MaterialTheme.typography.labelLarge,
                color = TextMuted,
            )
        }
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(end = 4.dp),
        ) {
            items(articles, key = { it.id }) { blog ->
                UpcomingReadCard(blog, onClick = { onArticleClick(blog.id) })
            }
        }
    }
}

@Composable
private fun UpcomingReadCard(blog: BlogUiModel, onClick: () -> Unit) {
    val cardWidth = if (isWideLayoutPlatform) 280.dp else 240.dp

    Column(
        modifier = Modifier
            .width(cardWidth)
            .shadow(4.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(CardDark)
            .border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = blog.category,
            style = MaterialTheme.typography.labelSmall,
            color = AccentPurpleLight,
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(AccentPurple.copy(alpha = 0.2f))
                .padding(horizontal = 10.dp, vertical = 4.dp),
        )
        Text(
            text = blog.title,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = "${blog.readTimeMinutes} min · ${blog.authorName}",
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted,
        )
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(SurfacePurple)
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            Text(
                text = "View Article",
                style = MaterialTheme.typography.labelMedium,
                color = TextPrimary,
            )
        }
    }
}

@Composable
private fun BlogDashboardCard(blog: BlogUiModel, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(CardDark)
            .border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AsyncImage(
            model = blog.imageUrl,
            contentDescription = blog.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(80.dp)
                .clip(RoundedCornerShape(12.dp)),
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = blog.category,
                style = MaterialTheme.typography.labelSmall,
                color = AccentPurpleLight,
            )
            Text(
                text = blog.title,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = blog.summary,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${blog.authorName} · ${blog.createdAt}",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
            )
        }
    }
}

@Composable
fun BlogDetailsScreen(
    uiState: ContentDetailUiState<com.kmp.cineverse.domain.blogs.Blog>,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDark),
    ) {
        BackHeader("Article", onBack)
        when (uiState) {
            ContentDetailUiState.Loading -> LoadingState()
            is ContentDetailUiState.Error -> ErrorState(uiState.message, onRetry)
            is ContentDetailUiState.Success -> {
                val blog = uiState.item
                val maxWidth = if (isWideLayoutPlatform) Modifier.fillMaxWidth(0.65f) else Modifier.fillMaxWidth()
                LazyColumn(
                    contentPadding = PaddingValues(
                        horizontal = if (isWideLayoutPlatform) 48.dp else 20.dp,
                        vertical = 16.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = if (isWideLayoutPlatform) Alignment.CenterHorizontally else Alignment.Start,
                ) {
                    item {
                        Column(modifier = maxWidth) {
                            AsyncImage(
                                model = blog.featuredImage,
                                contentDescription = blog.title,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(2f)
                                    .clip(RoundedCornerShape(16.dp)),
                                contentScale = ContentScale.Crop,
                            )
                            Text(
                                blog.title,
                                style = MaterialTheme.typography.displaySmall,
                                color = TextPrimary,
                                modifier = Modifier.padding(top = 24.dp),
                            )
                            Text(
                                blog.subtitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextSecondary,
                                modifier = Modifier.padding(top = 8.dp),
                            )
                            Text(
                                "${blog.author?.name ?: "Anonymous"} · ${blog.readTimeMinutes} min read · ${blog.createdAt}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = AccentPurpleLight,
                                modifier = Modifier.padding(top = 12.dp, bottom = 24.dp),
                            )
                            Text(
                                stripHtml(blog.mainContent),
                                style = if (isWideLayoutPlatform) {
                                    MaterialTheme.typography.bodyLarge
                                } else {
                                    MaterialTheme.typography.bodyMedium
                                },
                                color = TextSecondary,
                                lineHeight = MaterialTheme.typography.bodyLarge.lineHeight,
                            )
                        }
                    }
                }
            }
        }
    }
}
