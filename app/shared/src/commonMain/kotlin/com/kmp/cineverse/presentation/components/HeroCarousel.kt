package com.kmp.cineverse.presentation.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.kmp.cineverse.core.designsystem.AccentPurple
import com.kmp.cineverse.core.designsystem.CardDark
import com.kmp.cineverse.core.designsystem.RatingGold
import com.kmp.cineverse.presentation.compose.ComposeListKeys
import com.kmp.cineverse.presentation.compose.dedupeUiMoviesForCompose
import com.kmp.cineverse.presentation.state.MovieUiModel
import com.kmp.cineverse.presentation.state.displayRating
import com.kmp.cineverse.presentation.state.displayYear
import kotlin.math.absoluteValue

@OptIn(ExperimentalFoundationApi::class, ExperimentalSharedTransitionApi::class)
@Composable
fun HeroCarousel(
    movies: List<MovieUiModel>,
    onMovieClick: (MovieUiModel) -> Unit,
    modifier: Modifier = Modifier,
    pagerState: PagerState? = null,
    sharedTransitionScope: androidx.compose.animation.SharedTransitionScope? = null,
    animatedVisibilityScope: androidx.compose.animation.AnimatedVisibilityScope? = null,
) {
    val uniqueMovies = remember(movies) {
        movies.dedupeUiMoviesForCompose(screen = "HomeScreen", scope = "hero")
    }
    if (uniqueMovies.isEmpty()) return

    val resolvedPagerState = pagerState ?: rememberPagerState(pageCount = { uniqueMovies.size })
    val safeCurrentPage by remember {
        derivedStateOf {
            resolvedPagerState.currentPage.coerceIn(0, (uniqueMovies.size - 1).coerceAtLeast(0))
        }
    }
    val currentMovie by remember {
        derivedStateOf { uniqueMovies[safeCurrentPage] }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
        ) {
            val cardWidth = maxWidth * 0.72f
            val cardHeight = cardWidth * 1.35f

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(cardHeight + 24.dp),
                contentAlignment = Alignment.Center,
            ) {
                HorizontalPager(
                    state = resolvedPagerState,
                    key = { page ->
                        val safePage = page.coerceIn(0, (uniqueMovies.size - 1).coerceAtLeast(0))
                        ComposeListKeys.lazyItemKey("hero_pager", uniqueMovies[safePage].id, safePage)
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) { page ->
                    val safePage = page.coerceIn(0, (uniqueMovies.size - 1).coerceAtLeast(0))
                    val movie = uniqueMovies[safePage]
                    val pageOffset = (resolvedPagerState.currentPage - page) +
                        resolvedPagerState.currentPageOffsetFraction
                    val absOffset = pageOffset.absoluteValue.coerceIn(0f, 1f)
                    val scale = 0.88f + (1f - absOffset) * 0.12f
                    val alpha = 0.5f + (1f - absOffset) * 0.5f

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                                this.alpha = alpha
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (absOffset < 0.5f && page != safeCurrentPage) {
                            Box(
                                modifier = Modifier
                                    .width(cardWidth * 0.92f)
                                    .height(cardHeight * 0.92f)
                                    .offset(x = if (pageOffset > 0) 24.dp else (-24).dp)
                                    .shadow(12.dp, RoundedCornerShape(28.dp))
                                    .clip(RoundedCornerShape(28.dp))
                                    .background(CardDark.copy(alpha = 0.6f)),
                            )
                        }

                        StackedHeroCard(
                            movie = movie,
                            width = cardWidth,
                            height = cardHeight,
                            onClick = { onMovieClick(movie) },
                            sharedTransitionScope = sharedTransitionScope,
                            animatedVisibilityScope = animatedVisibilityScope,
                            isCurrentPage = page == safeCurrentPage,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        AnimatedContent(
            targetState = currentMovie.id,
            transitionSpec = {
                fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) togetherWith
                    fadeOut(spring(stiffness = Spring.StiffnessMediumLow))
            },
            label = "heroInfo",
            modifier = Modifier.padding(horizontal = 24.dp),
        ) { movieId ->
            val movie = uniqueMovies.firstOrNull { it.id == movieId } ?: currentMovie
            HeroMovieInfo(
                movie = movie,
                sharedTransitionScope = sharedTransitionScope,
                animatedVisibilityScope = animatedVisibilityScope,
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            HeroPageIndicator(
                pageCount = uniqueMovies.size,
                currentPage = safeCurrentPage,
                modifier = Modifier.padding(horizontal = 24.dp),
            )
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun StackedHeroCard(
    movie: MovieUiModel,
    width: Dp,
    height: Dp,
    onClick: () -> Unit,
    sharedTransitionScope: androidx.compose.animation.SharedTransitionScope? = null,
    animatedVisibilityScope: androidx.compose.animation.AnimatedVisibilityScope? = null,
    isCurrentPage: Boolean,
) {
    val posterModifier = if (
        isCurrentPage &&
        sharedTransitionScope != null &&
        animatedVisibilityScope != null
    ) {
        with(sharedTransitionScope) {
            Modifier.sharedElement(
                rememberSharedContentState(key = ComposeListKeys.sharedPosterKey(movie.id)),
                animatedVisibilityScope = animatedVisibilityScope,
            )
        }
    } else {
        Modifier
    }

    Box(
        modifier = Modifier
            .width(width)
            .height(height)
            .shadow(20.dp, RoundedCornerShape(28.dp))
            .clip(RoundedCornerShape(28.dp))
            .clickable(onClick = onClick)
            .then(posterModifier),
    ) {
        AsyncImage(
            model = ImageRequest.Builder(LocalPlatformContext.current)
                .data(movie.posterUrl ?: movie.backdropUrl)
                .crossfade(true)
                .build(),
            contentDescription = movie.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color(0x660F0C1D)),
                    ),
                ),
        )
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun HeroMovieInfo(
    movie: MovieUiModel,
    sharedTransitionScope: androidx.compose.animation.SharedTransitionScope? = null,
    animatedVisibilityScope: androidx.compose.animation.AnimatedVisibilityScope? = null,
) {
    val titleModifier = if (sharedTransitionScope != null && animatedVisibilityScope != null) {
        with(sharedTransitionScope) {
            Modifier.sharedBounds(
                rememberSharedContentState(key = ComposeListKeys.sharedTitleKey(movie.id)),
                animatedVisibilityScope = animatedVisibilityScope,
            )
        }
    } else {
        Modifier
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = movie.displayYear(),
            style = MaterialTheme.typography.labelLarge,
            color = Color.White.copy(alpha = 0.6f),
        )
        Text(
            text = movie.title,
            style = MaterialTheme.typography.headlineLarge,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = titleModifier,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HeroMetaChip(text = movie.language.replaceFirstChar { it.uppercase() })
            HeroMetaChip(text = estimateRuntime(movie.id))
            HeroMetaChip(
                text = movie.displayRating(),
                showStar = true,
                sharedTransitionScope = sharedTransitionScope,
                animatedVisibilityScope = animatedVisibilityScope,
                movieId = movie.id,
            )
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun HeroMetaChip(
    text: String,
    showStar: Boolean = false,
    sharedTransitionScope: androidx.compose.animation.SharedTransitionScope? = null,
    animatedVisibilityScope: androidx.compose.animation.AnimatedVisibilityScope? = null,
    movieId: String? = null,
) {
    val chipModifier = if (showStar && sharedTransitionScope != null && animatedVisibilityScope != null && movieId != null) {
        with(sharedTransitionScope) {
            Modifier.sharedElement(
                rememberSharedContentState(key = ComposeListKeys.sharedRatingKey(movieId)),
                animatedVisibilityScope = animatedVisibilityScope,
            )
        }
    } else {
        Modifier
    }

    Row(
        modifier = chipModifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = 0.12f))
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (showStar) {
            StarIcon(tint = RatingGold, size = 14.dp)
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = Color.White.copy(alpha = 0.9f),
        )
    }
}

@Composable
private fun HeroPageIndicator(
    pageCount: Int,
    currentPage: Int,
    modifier: Modifier = Modifier,
) {
    if (pageCount <= 1) return

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        repeat(pageCount.coerceAtMost(8)) { index ->
            val isActive = index == currentPage
            val width by animateFloatAsState(
                targetValue = if (isActive) 20f else 6f,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "dotWidth",
            )
            Box(
                modifier = Modifier
                    .size(width = width.dp, height = 6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(
                        if (isActive) AccentPurple else Color.White.copy(alpha = 0.3f),
                    ),
            )
        }
    }
}

private fun estimateRuntime(movieId: String): String {
    val hash = movieId.hashCode().absoluteValue
    val hours = (hash % 2) + 1
    val minutes = (hash % 50) + 10
    return "${hours}h ${minutes}min"
}
