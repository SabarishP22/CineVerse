package com.kmp.cineverse.presentation.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import com.kmp.cineverse.presentation.compose.ComposeListKeys
import com.kmp.cineverse.presentation.compose.dedupeUiMoviesForCompose
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.kmp.cineverse.core.designsystem.AccentPink
import com.kmp.cineverse.core.designsystem.BackgroundDark
import com.kmp.cineverse.core.designsystem.HeroGradient
import com.kmp.cineverse.core.designsystem.TextSecondary
import com.kmp.cineverse.presentation.state.MovieUiModel
import kotlin.math.absoluteValue

@OptIn(ExperimentalFoundationApi::class)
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

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(380.dp),
    ) {
        AnimatedContent(
            targetState = currentMovie.id,
            contentKey = { movieId -> ComposeListKeys.animatedContentKey("hero_backdrop", movieId) },
            transitionSpec = {
                fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) togetherWith
                    fadeOut(spring(stiffness = Spring.StiffnessMediumLow))
            },
            label = "heroBackdropCrossfade",
            modifier = Modifier.fillMaxSize(),
        ) { movieId ->
            val movie = uniqueMovies.firstOrNull { it.id == movieId } ?: currentMovie
            MovieBackdrop(
                url = movie.backdropUrl ?: movie.posterUrl,
                contentDescription = movie.title,
                modifier = Modifier.fillMaxSize(),
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(HeroGradient),
        )

        HorizontalPager(
            state = resolvedPagerState,
            key = { page ->
                val safePage = page.coerceIn(0, (uniqueMovies.size - 1).coerceAtLeast(0))
                ComposeListKeys.lazyItemKey("hero_pager", uniqueMovies[safePage].id, safePage)
            },
            contentPadding = PaddingValues(horizontal = 48.dp),
            pageSpacing = 16.dp,
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp),
        ) { page ->
            val safePage = page.coerceIn(0, (uniqueMovies.size - 1).coerceAtLeast(0))
            val movie = uniqueMovies[safePage]
            val pageOffset = (
                (resolvedPagerState.currentPage - page) + resolvedPagerState.currentPageOffsetFraction
                ).absoluteValue
            val scale = lerp(0.88f, 1f, 1f - pageOffset.coerceIn(0f, 1f))
            val parallax = lerp(30f, 0f, 1f - pageOffset.coerceIn(0f, 1f))

            Column(
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        translationX = parallax
                    }
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onMovieClick(movie) },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                MoviePoster(
                    url = movie.posterUrl,
                    contentDescription = movie.title,
                    modifier = Modifier.fillMaxWidth(),
                    height = 240.dp,
                    cornerRadius = 20.dp,
                    sharedTransitionScope = if (page == resolvedPagerState.currentPage) {
                        sharedTransitionScope
                    } else {
                        null
                    },
                    animatedVisibilityScope = if (page == resolvedPagerState.currentPage) {
                        animatedVisibilityScope
                    } else {
                        null
                    },
                    sharedKey = ComposeListKeys.sharedPosterKey(movie.id),
                )
                Text(
                    text = movie.title,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 12.dp),
                )
                Text(
                    text = "★ ${formatRating(movie.voteAverage)}  •  ${movie.language.uppercase()}",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                )
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(BackgroundDark.copy(alpha = 0.5f))
                .padding(horizontal = 12.dp, vertical = 6.dp),
        ) {
            Text(
                text = "Featured",
                style = MaterialTheme.typography.labelLarge,
                color = AccentPink,
            )
        }
    }
}

private fun formatRating(value: Double): String {
    val rounded = (value * 10).toInt() / 10.0
    val whole = rounded.toInt()
    val fraction = ((rounded - whole) * 10).toInt()
    return if (fraction == 0) "$whole.0" else "$whole.$fraction"
}
