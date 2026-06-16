package com.kmp.cineverse.presentation.home

import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.kmp.cineverse.core.designsystem.AccentPurple
import com.kmp.cineverse.core.designsystem.BackgroundDark
import com.kmp.cineverse.core.designsystem.TextMuted
import com.kmp.cineverse.core.designsystem.TextPrimary
import com.kmp.cineverse.presentation.components.ErrorState
import com.kmp.cineverse.presentation.components.StreamingHeroBanner
import com.kmp.cineverse.presentation.components.LoadingState
import com.kmp.cineverse.presentation.components.MovieHorizontalSection
import com.kmp.cineverse.presentation.compose.SharedTransitionClaimTracker
import com.kmp.cineverse.presentation.compose.dedupeUiMoviesForCompose
import com.kmp.cineverse.presentation.state.HomeUiState
import kotlinx.coroutines.flow.distinctUntilChanged

enum class HomeContentTab(val label: String) {
    Trending("Trending"),
    New("New"),
    Movies("Movies"),
    Series("Series"),
    TvShow("TV Show"),
    Cartoons("Cartoons"),
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onMovieClick: (String) -> Unit,
    onCategorySelected: (String?) -> Unit,
    onLoadMore: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: androidx.compose.animation.AnimatedVisibilityScope? = null,
) {
    var contentVisible by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf(HomeContentTab.Trending) }

    LaunchedEffect(uiState) {
        if (uiState is HomeUiState.Success) {
            contentVisible = true
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .statusBarsPadding(),
    ) {
        when (uiState) {
            HomeUiState.Loading -> LoadingState(message = "Discovering movies...")
            is HomeUiState.Error -> ErrorState(message = uiState.message, onRetry = onRetry)
            is HomeUiState.Success -> {
                val successState = uiState
                val categoryKey = successState.selectedCategory.orEmpty()
                val filterKey = successState.filterVersion

                val featuredMovies = remember(successState.featured, filterKey, selectedTab) {
                    when (selectedTab) {
                        HomeContentTab.New -> successState.recentlyReleased
                        HomeContentTab.Trending -> successState.trending
                        else -> successState.featured
                    }.dedupeUiMoviesForCompose(screen = "HomeScreen", scope = "featured")
                }

                val forYouMovies = remember(successState.popular, filterKey) {
                    successState.popular.dedupeUiMoviesForCompose(screen = "HomeScreen", scope = "forYou")
                }

                val heroPagerState = rememberPagerState(
                    initialPage = 0,
                    pageCount = { featuredMovies.size.coerceAtLeast(1) },
                )
                LaunchedEffect(featuredMovies.size, filterKey, selectedTab) {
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
                    contentPadding = PaddingValues(bottom = 100.dp),
                ) {
                    item(key = "tabs") {
                        ContentTabRow(
                            selectedTab = selectedTab,
                            onTabSelected = { tab ->
                                selectedTab = tab
                                when (tab) {
                                    HomeContentTab.Trending -> onCategorySelected(null)
                                    else -> Unit
                                }
                            },
                        )
                    }

                    item(key = "hero_${categoryKey}_${filterKey}_$selectedTab") {
                        val heroMovie = featuredMovies.getOrNull(
                            heroPagerState.currentPage.coerceIn(0, (featuredMovies.size - 1).coerceAtLeast(0)),
                        ) ?: featuredMovies.firstOrNull()
                        if (heroMovie != null) {
                            StreamingHeroBanner(
                                movie = heroMovie,
                                onPlayClick = { onMovieClick(heroMovie.id) },
                                onMovieClick = { onMovieClick(heroMovie.id) },
                                ranking = 1,
                                sharedTransitionScope = sharedTransitionScope,
                                animatedVisibilityScope = animatedVisibilityScope,
                            )
                        }
                    }

                    item(key = "categories_$filterKey") {
                        if (successState.categories.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(20.dp))
                            CategoryRow(
                                categories = successState.categories,
                                selected = successState.selectedCategory,
                                filterVersion = filterKey,
                                onCategorySelected = onCategorySelected,
                            )
                        }
                    }

                    item(key = "forYou_${categoryKey}_$filterKey") {
                        Spacer(modifier = Modifier.height(24.dp))
                        MovieHorizontalSection(
                            title = "Popular on CineVerse",
                            listScope = "forYou",
                            movies = forYouMovies,
                            onMovieClick = onMovieClick,
                            visible = contentVisible,
                            showSeeAll = true,
                            sharedTransitionScope = sharedTransitionScope,
                            animatedVisibilityScope = animatedVisibilityScope,
                            sharedClaimTracker = sharedClaimTracker,
                        )
                    }

                    item(key = "trending_${categoryKey}_$filterKey") {
                        Spacer(modifier = Modifier.height(16.dp))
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
private fun ContentTabRow(
    selectedTab: HomeContentTab,
    onTabSelected: (HomeContentTab) -> Unit,
) {
    val scrollState = rememberScrollState()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HomeContentTab.entries.forEach { tab ->
            val isSelected = tab == selectedTab
            val textColor by animateColorAsState(
                targetValue = if (isSelected) TextPrimary else TextMuted,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "tabColor",
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onTabSelected(tab) }
                    .padding(vertical = 4.dp),
            ) {
                Text(
                    text = tab.label,
                    style = if (isSelected) {
                        MaterialTheme.typography.titleMedium
                    } else {
                        MaterialTheme.typography.bodyLarge
                    },
                    color = textColor,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .height(3.dp)
                        .fillMaxWidth(0.6f)
                        .clip(RoundedCornerShape(2.dp))
                        .background(if (isSelected) AccentPurple else Color.Transparent),
                )
            }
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
            com.kmp.cineverse.presentation.components.CategoryChip(
                label = "All",
                selected = selected == null,
                onClick = { onCategorySelected(null) },
            )
        }
        categories.forEach { category ->
            key("${category}_$filterVersion") {
                com.kmp.cineverse.presentation.components.CategoryChip(
                    label = category,
                    selected = selected == category,
                    onClick = { onCategorySelected(category) },
                )
            }
        }
    }
}
