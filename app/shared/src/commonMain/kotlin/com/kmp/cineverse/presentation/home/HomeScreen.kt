package com.kmp.cineverse.presentation.home

import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.kmp.cineverse.core.designsystem.AccentPink
import com.kmp.cineverse.core.designsystem.BackgroundDark
import com.kmp.cineverse.core.designsystem.CardDark
import com.kmp.cineverse.presentation.components.CategoryChip
import com.kmp.cineverse.presentation.components.ErrorState
import com.kmp.cineverse.presentation.components.HeroCarousel
import com.kmp.cineverse.presentation.components.LoadingState
import com.kmp.cineverse.presentation.components.MovieHorizontalSection
import com.kmp.cineverse.presentation.components.SearchIcon
import com.kmp.cineverse.presentation.compose.SharedTransitionClaimTracker
import com.kmp.cineverse.presentation.compose.dedupeUiMoviesForCompose
import com.kmp.cineverse.presentation.state.HomeUiState
import kotlinx.coroutines.flow.distinctUntilChanged

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onMovieClick: (String) -> Unit,
    onSearchClick: () -> Unit,
    onCategorySelected: (String?) -> Unit,
    onLoadMore: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: androidx.compose.animation.AnimatedVisibilityScope? = null,
) {
    var contentVisible by remember { mutableStateOf(false) }

    LaunchedEffect(uiState) {
        if (uiState is HomeUiState.Success) {
            contentVisible = true
        }
    }

    BoxWithBackground(modifier = modifier) {
        when (uiState) {
            HomeUiState.Loading -> LoadingState(message = "Discovering movies...")
            is HomeUiState.Error -> ErrorState(message = uiState.message, onRetry = onRetry)
            is HomeUiState.Success -> {
                val successState = uiState
                val categoryKey = successState.selectedCategory.orEmpty()
                val filterKey = successState.filterVersion

                val featuredMovies = remember(successState.featured, filterKey) {
                    successState.featured.dedupeUiMoviesForCompose(screen = "HomeScreen", scope = "featured")
                }

                val heroPagerState = rememberPagerState(
                    initialPage = 0,
                    pageCount = { featuredMovies.size.coerceAtLeast(1) },
                )
                LaunchedEffect(featuredMovies.size, filterKey) {
                    if (featuredMovies.isNotEmpty() && heroPagerState.currentPage >= featuredMovies.size) {
                        heroPagerState.scrollToPage(0)
                    }
                }
                val heroCurrentMovieId = featuredMovies.getOrNull(
                    heroPagerState.currentPage.coerceIn(0, (featuredMovies.size - 1).coerceAtLeast(0)),
                )?.id
                val sharedClaimTracker = remember { SharedTransitionClaimTracker() }
                sharedClaimTracker.reset()
                heroCurrentMovieId?.let(sharedClaimTracker::reserve)

                val listState = rememberLazyListState()
                val shouldLoadMore by remember {
                    derivedStateOf {
                        val layoutInfo = listState.layoutInfo
                        val lastVisible = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                        lastVisible >= layoutInfo.totalItemsCount - 3
                    }
                }

                LaunchedEffect(listState) {
                    snapshotFlow { shouldLoadMore }
                        .distinctUntilChanged()
                        .collect { loadMore ->
                            if (loadMore && !successState.isLoadingMore) {
                                onLoadMore()
                            }
                        }
                }

                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 32.dp),
                ) {
                    item(key = "header") {
                        HomeHeader(onSearchClick = onSearchClick)
                    }

                    item(key = "hero_${categoryKey}_$filterKey") {
                        HeroCarousel(
                            movies = featuredMovies,
                            pagerState = heroPagerState,
                            onMovieClick = { onMovieClick(it.id) },
                            sharedTransitionScope = sharedTransitionScope,
                            animatedVisibilityScope = animatedVisibilityScope,
                        )
                    }

                    item(key = "categories_$filterKey") {
                        Spacer(modifier = Modifier.height(16.dp))
                        CategoryRow(
                            categories = successState.categories,
                            selected = successState.selectedCategory,
                            filterVersion = filterKey,
                            onCategorySelected = onCategorySelected,
                        )
                    }

                    item(key = "trending_${categoryKey}_$filterKey") {
                        MovieHorizontalSection(
                            title = "Trending Now",
                            listScope = "trending",
                            movies = successState.trending,
                            onMovieClick = onMovieClick,
                            visible = contentVisible,
                            sharedTransitionScope = sharedTransitionScope,
                            animatedVisibilityScope = animatedVisibilityScope,
                            sharedClaimTracker = sharedClaimTracker,
                        )
                    }

                    item(key = "popular_${categoryKey}_$filterKey") {
                        Spacer(modifier = Modifier.height(16.dp))
                        MovieHorizontalSection(
                            title = "Popular",
                            listScope = "popular",
                            movies = successState.popular,
                            onMovieClick = onMovieClick,
                            visible = contentVisible,
                            sharedTransitionScope = sharedTransitionScope,
                            animatedVisibilityScope = animatedVisibilityScope,
                            sharedClaimTracker = sharedClaimTracker,
                        )
                    }

                    item(key = "recent_${categoryKey}_$filterKey") {
                        Spacer(modifier = Modifier.height(16.dp))
                        MovieHorizontalSection(
                            title = "Recently Released",
                            listScope = "recent",
                            movies = successState.recentlyReleased,
                            onMovieClick = onMovieClick,
                            visible = contentVisible,
                            sharedTransitionScope = sharedTransitionScope,
                            animatedVisibilityScope = animatedVisibilityScope,
                            sharedClaimTracker = sharedClaimTracker,
                        )
                    }

                    if (successState.isLoadingMore) {
                        item(key = "loadingMore_$filterKey") {
                            LoadingState(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(80.dp),
                                message = "Loading more...",
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BoxWithBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDark),
    ) {
        content()
    }
}

@Composable
private fun HomeHeader(
    onSearchClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Welcome back",
                style = MaterialTheme.typography.bodyMedium,
                color = AccentPink,
            )
            Text(
                text = "CineVerse",
                style = MaterialTheme.typography.displayMedium,
            )
            Text(
                text = "Discover your next favorite film",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        IconButton(
            onClick = onSearchClick,
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(CardDark),
        ) {
            SearchIcon(
                tint = AccentPink,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@Composable
private fun CategoryRow(
    categories: List<String>,
    selected: String?,
    filterVersion: Int,
    onCategorySelected: (String?) -> Unit,
) {
    val scrollState = rememberScrollState()
    LaunchedEffect(filterVersion) {
        scrollState.scrollTo(0)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .horizontalScroll(scrollState)
            .padding(horizontal = 20.dp)
            .padding(bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        key("all_$filterVersion") {
            CategoryChip(
                label = "All",
                selected = selected == null,
                onClick = { onCategorySelected(null) },
            )
        }
        categories.forEach { category ->
            key("${category}_$filterVersion") {
                CategoryChip(
                    label = category,
                    selected = selected == category,
                    onClick = { onCategorySelected(category) },
                )
            }
        }
    }
}
