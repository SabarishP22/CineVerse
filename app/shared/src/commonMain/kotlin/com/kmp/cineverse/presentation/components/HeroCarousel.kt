package com.kmp.cineverse.presentation.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalSharedTransitionApi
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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kmp.cineverse.core.designsystem.AccentGradient
import com.kmp.cineverse.core.designsystem.AccentPink
import com.kmp.cineverse.core.designsystem.HeroBannerBottomGradient
import com.kmp.cineverse.core.designsystem.HeroBannerLeftGradient
import com.kmp.cineverse.presentation.compose.ComposeListKeys
import com.kmp.cineverse.presentation.compose.dedupeUiMoviesForCompose
import com.kmp.cineverse.presentation.state.MovieUiModel
import com.kmp.cineverse.presentation.state.displayRating
import com.kmp.cineverse.presentation.state.displayYear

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

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val heroHeight = when {
            maxHeight < 600.dp -> maxHeight * 0.5f
            maxHeight < 900.dp -> 450.dp
            else -> 520.dp.coerceIn(400.dp, 600.dp)
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(heroHeight),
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
                    .background(HeroBannerLeftGradient),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(HeroBannerBottomGradient),
            )

            HorizontalPager(
                state = resolvedPagerState,
                key = { page ->
                    val safePage = page.coerceIn(0, (uniqueMovies.size - 1).coerceAtLeast(0))
                    ComposeListKeys.lazyItemKey("hero_pager", uniqueMovies[safePage].id, safePage)
                },
                modifier = Modifier.fillMaxSize(),
            ) { page ->
                val safePage = page.coerceIn(0, (uniqueMovies.size - 1).coerceAtLeast(0))
                val movie = uniqueMovies[safePage]
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable { onMovieClick(movie) },
                )
            }

            HeroInfoOverlay(
                movie = currentMovie,
                onDetailsClick = { onMovieClick(currentMovie) },
                sharedTransitionScope = sharedTransitionScope,
                animatedVisibilityScope = animatedVisibilityScope,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 20.dp, vertical = 24.dp),
            )

            HeroPageIndicator(
                pageCount = uniqueMovies.size,
                currentPage = safeCurrentPage,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(horizontal = 20.dp, vertical = 24.dp),
            )

            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0x80090909))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            ) {
                Text(
                    text = "Featured",
                    style = MaterialTheme.typography.labelLarge,
                    color = AccentPink,
                )
            }

            MoviePoster(
                url = currentMovie.posterUrl,
                contentDescription = null,
                modifier = Modifier.size(1.dp),
                height = 1.dp,
                cornerRadius = 0.dp,
                sharedTransitionScope = sharedTransitionScope,
                animatedVisibilityScope = animatedVisibilityScope,
                sharedKey = ComposeListKeys.sharedPosterKey(currentMovie.id),
            )
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun HeroInfoOverlay(
    movie: MovieUiModel,
    onDetailsClick: () -> Unit,
    sharedTransitionScope: androidx.compose.animation.SharedTransitionScope?,
    animatedVisibilityScope: androidx.compose.animation.AnimatedVisibilityScope?,
    modifier: Modifier = Modifier,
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

    Column(
        modifier = modifier.widthIn(max = 520.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = movie.title,
            style = MaterialTheme.typography.headlineMedium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = titleModifier,
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RatingBadge(
                rating = movie.displayRating(),
                sharedTransitionScope = sharedTransitionScope,
                animatedVisibilityScope = animatedVisibilityScope,
                sharedKey = ComposeListKeys.sharedRatingKey(movie.id),
            )
            Text(
                text = movie.language.uppercase(),
                style = MaterialTheme.typography.labelLarge,
                color = Color.White.copy(alpha = 0.85f),
            )
            Text(
                text = movie.displayYear(),
                style = MaterialTheme.typography.labelLarge,
                color = Color.White.copy(alpha = 0.85f),
            )
        }

        Text(
            text = movie.overview,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.78f),
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
        )

        Spacer(modifier = Modifier.height(4.dp))

        Button(
            onClick = onDetailsClick,
            modifier = Modifier
                .height(44.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(AccentGradient),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
        ) {
            Text(
                text = "Watch Details",
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
            )
        }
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
            Box(
                modifier = Modifier
                    .size(width = if (isActive) 18.dp else 6.dp, height = 6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(
                        if (isActive) AccentPink else Color.White.copy(alpha = 0.35f),
                    ),
            )
        }
    }
}
