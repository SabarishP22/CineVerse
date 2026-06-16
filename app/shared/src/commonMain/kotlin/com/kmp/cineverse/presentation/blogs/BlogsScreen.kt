package com.kmp.cineverse.presentation.blogs

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.kmp.cineverse.core.designsystem.AccentPurple
import com.kmp.cineverse.core.designsystem.BackgroundDark
import com.kmp.cineverse.core.designsystem.TextMuted
import com.kmp.cineverse.core.designsystem.TextSecondary
import com.kmp.cineverse.data.mapper.stripHtml
import com.kmp.cineverse.isWideLayoutPlatform
import com.kmp.cineverse.presentation.components.BackHeader
import com.kmp.cineverse.presentation.components.ContentCard
import com.kmp.cineverse.presentation.components.EllipsisText
import com.kmp.cineverse.presentation.components.EmptyState
import com.kmp.cineverse.presentation.components.ErrorState
import com.kmp.cineverse.presentation.components.FixedContentCard
import com.kmp.cineverse.presentation.components.HorizontalCarouselSection
import com.kmp.cineverse.presentation.components.ListSkeleton
import com.kmp.cineverse.presentation.components.LoadingState
import com.kmp.cineverse.presentation.components.SectionHeader
import com.kmp.cineverse.presentation.components.UniformCardSizes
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
    Column(modifier = modifier.fillMaxSize().background(BackgroundDark).statusBarsPadding()) {
        SectionHeader(title = "Blogs", subtitle = "Stories & insights")
        when (val listState = uiState.listState) {
            ContentListUiState.Loading -> ListSkeleton(itemHeight = 120)
            is ContentListUiState.Error -> ErrorState(listState.message, onRetry)
            is ContentListUiState.Success -> {
                if (uiState.articles.isEmpty() && uiState.featured == null) {
                    EmptyState("No articles", "Check back later.")
                } else if (isWideLayoutPlatform) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        uiState.featured?.let { featured ->
                            item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) {
                                FeaturedArticle(featured, onClick = { onBlogClick(featured.id) })
                            }
                        }
                        items(uiState.articles, key = { it.id }) { blog ->
                            BlogCard(blog, onClick = { onBlogClick(blog.id) })
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 88.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        uiState.featured?.let { featured ->
                            item {
                                FeaturedArticle(featured, onClick = { onBlogClick(featured.id) })
                            }
                        }
                        if (uiState.articles.isNotEmpty()) {
                            item {
                                HorizontalCarouselSection(
                                    title = "Latest Articles",
                                    items = uiState.articles,
                                    key = { it.id },
                                ) { blog ->
                                    BlogCarouselCard(blog, onClick = { onBlogClick(blog.id) })
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FeaturedArticle(blog: BlogUiModel, onClick: () -> Unit) {
    ContentCard(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        AsyncImage(
            model = blog.imageUrl,
            contentDescription = blog.title,
            modifier = Modifier.fillMaxWidth().aspectRatio(if (isWideLayoutPlatform) 2.4f else 2f).clip(RoundedCornerShape(12.dp)),
            contentScale = ContentScale.Crop,
        )
        EllipsisText("Featured", style = MaterialTheme.typography.labelMedium, color = AccentPurple, modifier = Modifier.padding(top = 12.dp), maxLines = 1)
        EllipsisText(blog.title, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(top = 6.dp), maxLines = 2)
        EllipsisText(
            "${blog.authorName} · ${blog.readTimeMinutes} min read",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            modifier = Modifier.padding(top = 4.dp),
            maxLines = 1,
        )
    }
}

@Composable
private fun BlogCarouselCard(blog: BlogUiModel, onClick: () -> Unit) {
    FixedContentCard(
        width = UniformCardSizes.carouselBlogWidth,
        height = UniformCardSizes.carouselBlogHeight,
        onClick = onClick,
    ) {
        AsyncImage(
            model = blog.imageUrl,
            contentDescription = blog.title,
            modifier = Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(10.dp)),
            contentScale = ContentScale.Crop,
        )
        EllipsisText(blog.category, style = MaterialTheme.typography.labelMedium, color = AccentPurple, modifier = Modifier.padding(top = 8.dp), maxLines = 1)
        EllipsisText(blog.title, style = MaterialTheme.typography.titleSmall, maxLines = 2, modifier = Modifier.padding(top = 4.dp).height(40.dp))
        EllipsisText(blog.authorName, style = MaterialTheme.typography.labelSmall, color = TextMuted, modifier = Modifier.padding(top = 4.dp), maxLines = 1)
    }
}

@Composable
private fun BlogCard(blog: BlogUiModel, onClick: () -> Unit) {
    ContentCard(
        modifier = Modifier
            .fillMaxWidth()
            .height(UniformCardSizes.blogGridHeight)
            .clickable(onClick = onClick),
    ) {
        EllipsisText(blog.category, style = MaterialTheme.typography.labelMedium, color = AccentPurple, maxLines = 1)
        EllipsisText(blog.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 6.dp), maxLines = 2)
        EllipsisText(blog.summary, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 2, modifier = Modifier.padding(top = 6.dp))
        EllipsisText("${blog.authorName} · ${blog.createdAt}", style = MaterialTheme.typography.labelSmall, color = TextMuted, modifier = Modifier.padding(top = 8.dp), maxLines = 1)
    }
}

@Composable
fun BlogDetailsScreen(
    uiState: ContentDetailUiState<com.kmp.cineverse.domain.blogs.Blog>,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize().background(BackgroundDark)) {
        BackHeader("Article", onBack)
        when (uiState) {
            ContentDetailUiState.Loading -> LoadingState()
            is ContentDetailUiState.Error -> ErrorState(uiState.message, onRetry)
            is ContentDetailUiState.Success -> {
                val blog = uiState.item
                val maxWidth = if (isWideLayoutPlatform) Modifier.fillMaxWidth(0.65f) else Modifier.fillMaxWidth()
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = if (isWideLayoutPlatform) 48.dp else 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = if (isWideLayoutPlatform) androidx.compose.ui.Alignment.CenterHorizontally else androidx.compose.ui.Alignment.Start,
                ) {
                    item {
                        Column(modifier = maxWidth) {
                            AsyncImage(
                                model = blog.featuredImage,
                                contentDescription = blog.title,
                                modifier = Modifier.fillMaxWidth().aspectRatio(2f).clip(RoundedCornerShape(16.dp)),
                                contentScale = ContentScale.Crop,
                            )
                            Text(blog.title, style = MaterialTheme.typography.displaySmall, modifier = Modifier.padding(top = 24.dp))
                            Text(blog.subtitle, style = MaterialTheme.typography.titleMedium, color = TextSecondary, modifier = Modifier.padding(top = 8.dp))
                            Text(
                                "${blog.author?.name ?: "Anonymous"} · ${blog.readTimeMinutes} min read · ${blog.createdAt}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = AccentPurple,
                                modifier = Modifier.padding(top = 12.dp, bottom = 24.dp),
                            )
                            Text(
                                stripHtml(blog.mainContent),
                                style = if (isWideLayoutPlatform) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.bodyMedium,
                                lineHeight = MaterialTheme.typography.bodyLarge.lineHeight,
                            )
                        }
                    }
                }
            }
        }
    }
}
