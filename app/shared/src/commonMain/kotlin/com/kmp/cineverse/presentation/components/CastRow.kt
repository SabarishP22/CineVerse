package com.kmp.cineverse.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.kmp.cineverse.core.designsystem.AccentPurple
import com.kmp.cineverse.core.designsystem.CardDark
import com.kmp.cineverse.core.designsystem.TextSecondary
import com.kmp.cineverse.core.utils.toInitials
import com.kmp.cineverse.domain.model.Cast
import com.kmp.cineverse.presentation.compose.ComposeListKeys
import com.kmp.cineverse.presentation.compose.SharedTransitionClaimTracker
import com.kmp.cineverse.presentation.compose.dedupeUiMoviesForCompose

@Composable
fun CastRow(
    casts: List<Cast>,
    modifier: Modifier = Modifier,
) {
    val uniqueCasts = remember(casts) {
        ComposeListKeys.dedupeByIdPreservingOrder("DetailsScreen", "cast", casts) { it.id }
    }

    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        itemsIndexed(
            items = uniqueCasts,
            key = { index, cast -> ComposeListKeys.lazyItemKey("cast", cast.id, index) },
        ) { index, cast ->
            CastAvatar(cast = cast, index = index)
        }
    }
}

@Composable
private fun CastAvatar(
    cast: Cast,
    index: Int,
    modifier: Modifier = Modifier,
) {
    val alpha by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(
            dampingRatio = 0.7f,
            stiffness = 400f,
            visibilityThreshold = 0.01f,
        ),
        label = "castAlpha-$index",
    )
    val scale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(
            dampingRatio = 0.65f,
            stiffness = 350f,
        ),
        label = "castScale-$index",
    )

    Column(
        modifier = modifier
            .width(80.dp)
            .graphicsLayer {
                this.alpha = alpha
                scaleX = scale
                scaleY = scale
            },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(CardDark),
            contentAlignment = Alignment.Center,
        ) {
            if (cast.profilePath != null) {
                AsyncImage(
                    model = ImageRequest.Builder(coil3.compose.LocalPlatformContext.current)
                        .data(cast.profilePath)
                        .crossfade(true)
                        .build(),
                    contentDescription = cast.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(16.dp)),
                )
            } else {
                Text(
                    text = cast.name.toInitials(),
                    style = MaterialTheme.typography.titleMedium,
                    color = AccentPurple,
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = cast.name,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
        Text(
            text = cast.character,
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
fun InlineSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    showSeeAll: Boolean = false,
    onSeeAllClick: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
        )
        if (showSeeAll) {
            Text(
                text = "See all",
                style = MaterialTheme.typography.labelLarge,
                color = AccentPurple,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(enabled = onSeeAllClick != null) { onSeeAllClick?.invoke() }
                    .padding(horizontal = 4.dp, vertical = 2.dp),
            )
        }
    }
}

@Composable
fun MovieHorizontalSection(
    title: String,
    movies: List<com.kmp.cineverse.presentation.state.MovieUiModel>,
    onMovieClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    listScope: String,
    screenName: String = "HomeScreen",
    visible: Boolean = true,
    showSeeAll: Boolean = false,
    onSeeAllClick: (() -> Unit)? = null,
    sharedTransitionScope: androidx.compose.animation.SharedTransitionScope? = null,
    animatedVisibilityScope: androidx.compose.animation.AnimatedVisibilityScope? = null,
    sharedClaimTracker: SharedTransitionClaimTracker? = null,
) {
    val uniqueMovies = remember(movies, listScope) {
        movies.dedupeUiMoviesForCompose(screen = screenName, scope = listScope)
    }

    Column(modifier = modifier) {
        InlineSectionHeader(title = title, showSeeAll = showSeeAll, onSeeAllClick = onSeeAllClick)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            itemsIndexed(
                items = uniqueMovies,
                key = { index, movie -> ComposeListKeys.lazyItemKey(listScope, movie.id, index) },
            ) { index, movie ->
                val canShare = sharedClaimTracker?.claim(movie.id) ?: true
                MovieCard(
                    movie = movie,
                    onClick = { onMovieClick(movie.id) },
                    visible = visible,
                    index = index,
                    sharedTransitionScope = if (canShare) sharedTransitionScope else null,
                    animatedVisibilityScope = if (canShare) animatedVisibilityScope else null,
                )
            }
        }
    }
}
