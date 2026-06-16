package com.kmp.cineverse.presentation.details

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import com.kmp.cineverse.presentation.components.BackIcon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.kmp.cineverse.core.designsystem.AccentPink
import com.kmp.cineverse.core.designsystem.BackgroundDark
import com.kmp.cineverse.core.designsystem.HeroGradient
import com.kmp.cineverse.core.designsystem.TextSecondary
import com.kmp.cineverse.core.utils.displayRating
import com.kmp.cineverse.core.utils.displayYear
import com.kmp.cineverse.presentation.components.CastRow
import com.kmp.cineverse.presentation.components.ErrorState
import com.kmp.cineverse.presentation.components.LoadingState
import com.kmp.cineverse.presentation.components.MovieBackdrop
import com.kmp.cineverse.presentation.components.MovieHorizontalSection
import com.kmp.cineverse.presentation.components.MoviePoster
import com.kmp.cineverse.presentation.components.RatingBadge
import com.kmp.cineverse.presentation.components.SectionHeader
import com.kmp.cineverse.presentation.components.WatchButton
import com.kmp.cineverse.isWideLayoutPlatform
import com.kmp.cineverse.presentation.compose.ComposeListKeys
import com.kmp.cineverse.presentation.state.DetailsUiState

@Composable
fun DetailsScreen(
    uiState: DetailsUiState,
    onBack: () -> Unit,
    onMovieClick: (String) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: androidx.compose.animation.AnimatedVisibilityScope? = null,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDark),
    ) {
        when (uiState) {
            DetailsUiState.Loading -> LoadingState(message = "Loading details...")
            is DetailsUiState.Error -> ErrorState(message = uiState.message, onRetry = onRetry)
            is DetailsUiState.Success -> {
                val movie = uiState.movie
                val listState = rememberLazyListState()
                val showWatchButton by remember {
                    derivedStateOf { listState.firstVisibleItemIndex > 0 }
                }

                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 100.dp),
                ) {
                    item(key = "header") {
                        CollapsingHeader(
                            backdropUrl = movie.backdropUrl ?: movie.posterUrl,
                            posterUrl = movie.posterUrl,
                            title = movie.title,
                            scrollOffset = listState.firstVisibleItemScrollOffset,
                            onBack = onBack,
                            rating = movie.displayRating(),
                            movieId = movie.id,
                            sharedTransitionScope = sharedTransitionScope,
                            animatedVisibilityScope = animatedVisibilityScope,
                        )
                    }

                    item(key = "metadata") {
                        MetadataSection(
                            title = movie.title,
                            year = movie.displayYear(),
                            language = movie.language.uppercase(),
                            voteCount = movie.voteCount,
                            rating = movie.displayRating(),
                            sharedTransitionScope = sharedTransitionScope,
                            animatedVisibilityScope = animatedVisibilityScope,
                            movieId = movie.id,
                        )
                    }

                    item(key = "overview") {
                        SectionHeader(title = "Overview")
                        Text(
                            text = movie.overview,
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextSecondary,
                            modifier = Modifier.padding(horizontal = 20.dp),
                        )
                    }

                    if (movie.casts.isNotEmpty()) {
                        item(key = "castHeader") {
                            Spacer(modifier = Modifier.height(24.dp))
                            SectionHeader(title = "Cast")
                        }
                        item(key = "cast") {
                            Spacer(modifier = Modifier.height(8.dp))
                            CastRow(casts = movie.casts)
                        }
                    }

                    if (uiState.similarMovies.isNotEmpty()) {
                        item(key = "similar") {
                            Spacer(modifier = Modifier.height(24.dp))
                            MovieHorizontalSection(
                                title = "Similar Movies",
                                listScope = "similar",
                                screenName = "DetailsScreen",
                                movies = uiState.similarMovies,
                                onMovieClick = onMovieClick,
                                sharedTransitionScope = sharedTransitionScope,
                                animatedVisibilityScope = animatedVisibilityScope,
                            )
                        }
                    }
                }

                WatchButton(
                    visible = showWatchButton,
                    onClick = { },
                    modifier = Modifier.align(Alignment.BottomCenter),
                )
            }
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun CollapsingHeader(
    backdropUrl: String?,
    posterUrl: String?,
    title: String,
    scrollOffset: Int,
    onBack: () -> Unit,
    rating: String,
    movieId: String,
    sharedTransitionScope: SharedTransitionScope?,
    animatedVisibilityScope: androidx.compose.animation.AnimatedVisibilityScope?,
) {
    val headerHeight = if (isWideLayoutPlatform) 520.dp else 320.dp
    val collapseFraction = (scrollOffset / (headerHeight.value * 1.25f)).coerceIn(0f, 1f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(headerHeight),
    ) {
        MovieBackdrop(
            url = backdropUrl,
            contentDescription = title,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationY = scrollOffset * 0.4f
                    alpha = 1f - collapseFraction * 0.3f
                },
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(HeroGradient),
        )

        IconButton(
            onClick = onBack,
            modifier = Modifier
                .padding(12.dp)
                .align(Alignment.TopStart)
                .clip(RoundedCornerShape(12.dp))
                .background(BackgroundDark.copy(alpha = 0.5f)),
        ) {
            BackIcon(tint = AccentPink)
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(20.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            MoviePoster(
                url = posterUrl,
                contentDescription = title,
                modifier = Modifier.size(width = 110.dp, height = 160.dp),
                height = 160.dp,
                cornerRadius = 16.dp,
                sharedTransitionScope = sharedTransitionScope,
                animatedVisibilityScope = animatedVisibilityScope,
                sharedKey = ComposeListKeys.sharedPosterKey(movieId),
            )
            Column(
                modifier = Modifier
                    .padding(start = 16.dp)
                    .weight(1f),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    maxLines = 3,
                    modifier = if (sharedTransitionScope != null && animatedVisibilityScope != null) {
                        with(sharedTransitionScope) {
                            Modifier.sharedBounds(
                                rememberSharedContentState(key = ComposeListKeys.sharedTitleKey(movieId)),
                                animatedVisibilityScope = animatedVisibilityScope,
                            )
                        }
                    } else {
                        Modifier
                    },
                )
                Spacer(modifier = Modifier.height(8.dp))
                RatingBadge(
                    rating = rating,
                    sharedTransitionScope = sharedTransitionScope,
                    animatedVisibilityScope = animatedVisibilityScope,
                    sharedKey = ComposeListKeys.sharedRatingKey(movieId),
                )
            }
        }
    }
}

@Composable
private fun MetadataSection(
    title: String,
    year: String,
    language: String,
    voteCount: Int,
    rating: String,
    movieId: String,
    sharedTransitionScope: SharedTransitionScope?,
    animatedVisibilityScope: androidx.compose.animation.AnimatedVisibilityScope?,
) {
    Column(
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp),
        ) {
            MetadataChip(text = year)
            MetadataChip(text = language)
            MetadataChip(text = "$voteCount votes")
        }
    }
}

@Composable
private fun MetadataChip(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = TextSecondary,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(com.kmp.cineverse.core.designsystem.CardDark)
            .padding(horizontal = 12.dp, vertical = 6.dp),
    )
}
