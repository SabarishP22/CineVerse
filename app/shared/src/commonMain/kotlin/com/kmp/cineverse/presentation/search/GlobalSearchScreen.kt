package com.kmp.cineverse.presentation.search

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import com.kmp.cineverse.domain.usecase.SearchResultCategory
import com.kmp.cineverse.isWideLayoutPlatform
import com.kmp.cineverse.presentation.components.CineVerseSearchField
import com.kmp.cineverse.presentation.components.ContentCard
import com.kmp.cineverse.presentation.components.EllipsisText
import com.kmp.cineverse.presentation.components.EmptyState
import com.kmp.cineverse.presentation.components.FixedContentCard
import com.kmp.cineverse.presentation.components.HorizontalCarouselSection
import com.kmp.cineverse.presentation.components.MovieGridCard
import com.kmp.cineverse.presentation.components.SectionHeader
import com.kmp.cineverse.presentation.components.UniformCardSizes
import com.kmp.cineverse.presentation.profile.ProfileScreen
import com.kmp.cineverse.presentation.state.BlogUiModel
import com.kmp.cineverse.presentation.state.JobUiModel
import com.kmp.cineverse.presentation.state.MovieUiModel
import com.kmp.cineverse.presentation.state.PhotoUiModel
import com.kmp.cineverse.presentation.state.ProductUiModel
import com.kmp.cineverse.presentation.state.formatPrice

@Composable
fun GlobalSearchScreen(
    uiState: GlobalSearchUiState,
    onQueryChange: (String) -> Unit,
    onCategorySelected: (SearchResultCategory) -> Unit,
    onMovieClick: (String) -> Unit,
    onProductClick: (String) -> Unit,
    onJobClick: (String) -> Unit,
    onPhotoClick: (String) -> Unit,
    onBlogClick: (String) -> Unit,
    savedCount: Int,
    onSavedClick: () -> Unit,
    showProfile: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .statusBarsPadding(),
    ) {
        if (showProfile) {
            ProfileScreen(
                savedCount = savedCount,
                onSavedClick = onSavedClick,
                modifier = if (isWideLayoutPlatform) Modifier else Modifier.weight(0.35f),
            )
        }
        SectionHeader(
            title = if (showProfile) "Search" else "Global Search",
            subtitle = "Search across all content",
        )
        CineVerseSearchField(
            query = uiState.query,
            onQueryChange = onQueryChange,
            placeholder = "Search movies, products, jobs, photos, blogs...",
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        )

        if (uiState.hasSearched && uiState.availableCategories.size > 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                uiState.availableCategories.forEach { category ->
                    val count = uiState.countFor(category)
                    FilterChip(
                        selected = uiState.selectedCategory == category,
                        onClick = { onCategorySelected(category) },
                        label = {
                            Text(
                                if (category == SearchResultCategory.All) {
                                    "${category.label} ($count)"
                                } else {
                                    "${category.label} ($count)"
                                },
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AccentPurple.copy(alpha = 0.35f),
                        ),
                    )
                }
            }
        }

        if (uiState.isWarming || uiState.isSearching) {
            CircularProgressIndicator(color = AccentPurple, modifier = Modifier.padding(24.dp))
        }

        LazyColumn(
            contentPadding = PaddingValues(bottom = if (showProfile && !isWideLayoutPlatform) 16.dp else 88.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            if (uiState.isEmpty) {
                item { EmptyState("No results", "Try a different search term or category.") }
            }

            if (uiState.showMovies) {
                item {
                    HorizontalCarouselSection(
                        title = "Movies",
                        items = uiState.movies,
                        key = { it.id },
                    ) { movie ->
                        MovieSearchCard(movie, onClick = { onMovieClick(movie.id) })
                    }
                }
            }

            if (uiState.showProducts) {
                item {
                    HorizontalCarouselSection(
                        title = "Products",
                        items = uiState.products,
                        key = { it.id },
                    ) { product ->
                        ProductSearchCard(product, onClick = { onProductClick(product.id) })
                    }
                }
            }

            if (uiState.showJobs) {
                item {
                    if (isWideLayoutPlatform) {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                            Text("Jobs", style = MaterialTheme.typography.titleLarge, color = AccentPurple)
                            uiState.jobs.forEach { job ->
                                JobSearchCard(
                                    job,
                                    onClick = { onJobClick(job.id) },
                                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                                    useCarouselSize = false,
                                )
                            }
                        }
                    } else {
                        HorizontalCarouselSection(
                            title = "Jobs",
                            items = uiState.jobs,
                            key = { it.id },
                        ) { job ->
                            JobSearchCard(job, onClick = { onJobClick(job.id) }, useCarouselSize = true)
                        }
                    }
                }
            }

            if (uiState.showPhotos) {
                item {
                    HorizontalCarouselSection(
                        title = "Photos",
                        items = uiState.photos,
                        key = { it.id },
                    ) { photo ->
                        PhotoSearchCard(photo, onClick = { onPhotoClick(photo.id) })
                    }
                }
            }

            if (uiState.showBlogs) {
                item {
                    HorizontalCarouselSection(
                        title = "Blogs",
                        items = uiState.blogs,
                        key = { it.id },
                    ) { blog ->
                        BlogSearchCard(blog, onClick = { onBlogClick(blog.id) })
                    }
                }
            }
        }
    }
}

@Composable
private fun MovieSearchCard(movie: MovieUiModel, onClick: () -> Unit) {
    MovieGridCard(
        movie = movie,
        onClick = onClick,
        modifier = Modifier.width(if (isWideLayoutPlatform) 160.dp else 140.dp),
    )
}

@Composable
private fun ProductSearchCard(product: ProductUiModel, onClick: () -> Unit) {
    val width = if (isWideLayoutPlatform) UniformCardSizes.carouselProductWidth else 150.dp
    FixedContentCard(
        width = width,
        height = UniformCardSizes.carouselProductHeight,
        onClick = onClick,
    ) {
        AsyncImage(
            model = product.imageUrl,
            contentDescription = product.name,
            modifier = Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(12.dp)),
            contentScale = ContentScale.Crop,
        )
        EllipsisText(
            text = product.name,
            style = MaterialTheme.typography.titleSmall,
            maxLines = 2,
            modifier = Modifier.padding(top = 8.dp).height(40.dp),
        )
        EllipsisText(
            text = product.price.formatPrice(),
            style = MaterialTheme.typography.labelLarge,
            color = AccentPurple,
            modifier = Modifier.padding(top = 4.dp),
            maxLines = 1,
        )
    }
}

@Composable
private fun JobSearchCard(
    job: JobUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    useCarouselSize: Boolean = true,
) {
    val cardModifier = if (useCarouselSize) {
        Modifier.width(UniformCardSizes.carouselJobWidth).height(UniformCardSizes.carouselJobHeight)
    } else {
        modifier.height(UniformCardSizes.carouselJobHeight)
    }
    ContentCard(modifier = cardModifier.clickable(onClick = onClick)) {
        EllipsisText(job.title, style = MaterialTheme.typography.titleMedium, maxLines = 2, modifier = Modifier.height(44.dp))
        EllipsisText(job.company, style = MaterialTheme.typography.bodyMedium, color = AccentPurple, modifier = Modifier.padding(top = 4.dp), maxLines = 1)
        EllipsisText(job.location, style = MaterialTheme.typography.bodySmall, color = TextSecondary, modifier = Modifier.padding(top = 2.dp), maxLines = 1)
    }
}

@Composable
private fun PhotoSearchCard(photo: PhotoUiModel, onClick: () -> Unit) {
    val width = if (isWideLayoutPlatform) UniformCardSizes.carouselPhotoWidth else 130.dp
    Column(
        modifier = Modifier
            .width(width)
            .height(UniformCardSizes.carouselPhotoImageHeight + UniformCardSizes.carouselPhotoCaptionHeight)
            .clickable(onClick = onClick),
    ) {
        AsyncImage(
            model = photo.url,
            contentDescription = photo.caption,
            modifier = Modifier.fillMaxWidth().height(UniformCardSizes.carouselPhotoImageHeight).clip(RoundedCornerShape(12.dp)),
            contentScale = ContentScale.Crop,
        )
        EllipsisText(
            text = photo.caption,
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
            maxLines = 2,
            modifier = Modifier.padding(top = 6.dp).height(UniformCardSizes.carouselPhotoCaptionHeight),
        )
    }
}

@Composable
private fun BlogSearchCard(blog: BlogUiModel, onClick: () -> Unit) {
    val width = if (isWideLayoutPlatform) UniformCardSizes.carouselBlogWidth else 240.dp
    FixedContentCard(
        width = width,
        height = UniformCardSizes.carouselBlogHeight,
        onClick = onClick,
    ) {
        AsyncImage(
            model = blog.imageUrl,
            contentDescription = blog.title,
            modifier = Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(12.dp)),
            contentScale = ContentScale.Crop,
        )
        EllipsisText(
            blog.category,
            style = MaterialTheme.typography.labelMedium,
            color = AccentPurple,
            modifier = Modifier.padding(top = 8.dp),
            maxLines = 1,
        )
        EllipsisText(
            blog.title,
            style = MaterialTheme.typography.titleSmall,
            maxLines = 2,
            modifier = Modifier.padding(top = 4.dp).height(40.dp),
        )
    }
}
