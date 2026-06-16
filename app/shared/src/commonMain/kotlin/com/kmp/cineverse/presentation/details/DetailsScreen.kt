package com.kmp.cineverse.presentation.details

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kmp.cineverse.core.designsystem.AccentPurple
import com.kmp.cineverse.core.designsystem.BackgroundDark
import com.kmp.cineverse.core.designsystem.GlassBorder
import com.kmp.cineverse.core.designsystem.GlassWhite
import com.kmp.cineverse.core.designsystem.RatingGold
import com.kmp.cineverse.core.designsystem.TextMuted
import com.kmp.cineverse.core.designsystem.TextSecondary
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import com.kmp.cineverse.presentation.components.EpisodeCarousel
import com.kmp.cineverse.presentation.components.SeasonTabRow
import com.kmp.cineverse.presentation.components.StreamingActionButton
import com.kmp.cineverse.presentation.components.StreamingCircleButton
import com.kmp.cineverse.presentation.state.contentTypeLabel
import com.kmp.cineverse.presentation.state.estimateSeasonCount
import com.kmp.cineverse.presentation.state.generateSeasons
import com.kmp.cineverse.isWideLayoutPlatform
import com.kmp.cineverse.domain.model.Movie
import com.kmp.cineverse.presentation.components.BackIcon
import com.kmp.cineverse.presentation.components.CastRow
import com.kmp.cineverse.presentation.components.ErrorState
import com.kmp.cineverse.presentation.components.HeartIcon
import com.kmp.cineverse.presentation.components.LoadingState
import com.kmp.cineverse.presentation.components.MoreIcon
import com.kmp.cineverse.presentation.components.MovieBackdrop
import com.kmp.cineverse.presentation.components.MovieHorizontalSection
import com.kmp.cineverse.presentation.components.PlayIcon
import com.kmp.cineverse.presentation.components.SectionHeader
import com.kmp.cineverse.presentation.components.StarIcon
import com.kmp.cineverse.presentation.components.ThumbsUpIcon
import com.kmp.cineverse.presentation.compose.ComposeListKeys
import com.kmp.cineverse.presentation.state.DetailsUiState
import com.kmp.cineverse.presentation.state.MovieUiModel
import com.kmp.cineverse.core.utils.displayRating
import com.kmp.cineverse.presentation.state.displayYear
import com.kmp.cineverse.presentation.state.toUiModel
import kotlin.math.absoluteValue

@Composable
fun DetailsScreen(
    uiState: DetailsUiState,
    onBack: () -> Unit,
    onMovieClick: (String) -> Unit,
    onRetry: () -> Unit,
    isSaved: Boolean,
    onToggleSaved: (MovieUiModel) -> Unit,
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
                val movieUi = remember(movie) { movie.toUiModel() }
                val seasons = remember(movie.id) { movieUi.generateSeasons() }
                var selectedSeasonIndex by remember(movie.id) { mutableIntStateOf(0) }
                val selectedSeason = seasons.getOrElse(selectedSeasonIndex) { seasons.first() }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 100.dp),
                ) {
                    item(key = "header") {
                        StreamingDetailHero(
                            movie = movie,
                            movieUi = movieUi,
                            onBack = onBack,
                            sharedTransitionScope = sharedTransitionScope,
                            animatedVisibilityScope = animatedVisibilityScope,
                        )
                    }

                    item(key = "seasonTabs") {
                        Spacer(modifier = Modifier.height(8.dp))
                        val scrollState = rememberScrollState()
                        Row(modifier = Modifier.horizontalScroll(scrollState)) {
                            SeasonTabRow(
                                seasons = seasons.map { it.label },
                                selectedIndex = selectedSeasonIndex,
                                onSeasonSelected = { selectedSeasonIndex = it },
                            )
                        }
                    }

                    item(key = "episodes_${selectedSeasonIndex}") {
                        Spacer(modifier = Modifier.height(12.dp))
                        EpisodeCarousel(
                            episodes = selectedSeason.episodes,
                            onEpisodeClick = { },
                        )
                    }

                    item(key = "content") {
                        DetailsContent(
                            movie = movie,
                            isSaved = isSaved,
                            onToggleSaved = { onToggleSaved(movieUi) },
                            sharedTransitionScope = sharedTransitionScope,
                            animatedVisibilityScope = animatedVisibilityScope,
                        )
                    }

                    if (movie.casts.isNotEmpty()) {
                        item(key = "castHeader") {
                            Spacer(modifier = Modifier.height(24.dp))
                            SectionHeader(title = "Cast", showSeeAll = true)
                        }
                        item(key = "cast") {
                            Spacer(modifier = Modifier.height(8.dp))
                            CastRow(casts = movie.casts)
                        }
                    }

                    item(key = "synopsis") {
                        Spacer(modifier = Modifier.height(24.dp))
                        SectionHeader(title = "Synopsis")
                        Text(
                            text = movie.overview,
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextSecondary,
                            modifier = Modifier.padding(horizontal = 20.dp),
                            lineHeight = MaterialTheme.typography.bodyLarge.lineHeight,
                        )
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
            }
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun StreamingDetailHero(
    movie: Movie,
    movieUi: MovieUiModel,
    onBack: () -> Unit,
    sharedTransitionScope: SharedTransitionScope?,
    animatedVisibilityScope: androidx.compose.animation.AnimatedVisibilityScope?,
) {
    val heroHeight = if (isWideLayoutPlatform) 480.dp else 520.dp

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(heroHeight),
    ) {
        MovieBackdrop(
            url = movie.backdropUrl ?: movie.posterUrl,
            contentDescription = movie.title,
            modifier = Modifier.fillMaxSize(),
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x660F0C1D),
                            Color(0x990F0C1D),
                            BackgroundDark,
                        ),
                    ),
                ),
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(GlassWhite)
                    .border(1.dp, GlassBorder, CircleShape),
            ) {
                BackIcon(tint = Color.White)
            }
            IconButton(
                onClick = { },
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(GlassWhite)
                    .border(1.dp, GlassBorder, CircleShape),
            ) {
                MoreIcon(tint = Color.White)
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = 20.dp, vertical = 24.dp)
                .fillMaxWidth(if (isWideLayoutPlatform) 0.6f else 1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(AccentPurple),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("C", style = MaterialTheme.typography.labelSmall, color = Color.White)
                }
                Text(
                    text = "CineVerse original",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.7f),
                )
            }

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

            Text(
                text = movie.title,
                style = MaterialTheme.typography.displayMedium,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = titleModifier,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetadataChip(text = movieUi.displayYear())
                MetadataChip(text = movieUi.estimateSeasonCount())
                MetadataChip(text = movieUi.contentTypeLabel())
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(GlassWhite)
                        .border(1.dp, GlassBorder, RoundedCornerShape(20.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    StarIcon(tint = RatingGold, size = 14.dp)
                    Text(
                        text = movie.displayRating(),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                    )
                }
            }

            Text(
                text = movie.overview,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.75f),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StreamingActionButton(
                    text = "Play S1 E1",
                    onClick = { },
                    primary = true,
                )
                StreamingCircleButton(label = "+", onClick = { })
                StreamingCircleButton(label = "i", onClick = { })
            }
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun CinematicHeader(
    movie: Movie,
    onBack: () -> Unit,
    sharedTransitionScope: SharedTransitionScope?,
    animatedVisibilityScope: androidx.compose.animation.AnimatedVisibilityScope?,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(280.dp),
    ) {
        MovieBackdrop(
            url = movie.backdropUrl ?: movie.posterUrl,
            contentDescription = movie.title,
            modifier = Modifier.fillMaxSize(),
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x660F0C1D),
                            Color(0xCC0F0C1D),
                            BackgroundDark,
                        ),
                    ),
                ),
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(GlassWhite)
                    .border(1.dp, GlassBorder, CircleShape),
            ) {
                BackIcon(tint = Color.White)
            }
            IconButton(
                onClick = { },
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(GlassWhite)
                    .border(1.dp, GlassBorder, CircleShape),
            ) {
                MoreIcon(tint = Color.White)
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(72.dp)
                .clip(CircleShape)
                .background(GlassWhite)
                .border(1.dp, GlassBorder, CircleShape)
                .clickable { },
            contentAlignment = Alignment.Center,
        ) {
            PlayIcon(tint = Color.White, iconSize = 32.dp)
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun DetailsContent(
    movie: Movie,
    isSaved: Boolean,
    onToggleSaved: () -> Unit,
    sharedTransitionScope: SharedTransitionScope?,
    animatedVisibilityScope: androidx.compose.animation.AnimatedVisibilityScope?,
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
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = formatReleaseDate(movie.releaseDate),
            style = MaterialTheme.typography.labelLarge,
            color = TextMuted,
        )
        Text(
            text = movie.title,
            style = MaterialTheme.typography.displayMedium,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
            modifier = titleModifier,
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetadataChip(text = estimateRuntime(movie.id))
            MetadataChip(text = movie.language.replaceFirstChar { it.uppercase() })
            MetadataChip(text = "Movie")
            MetadataChip(text = if (movie.adult) "18+" else "7+")
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StarIcon(tint = RatingGold, size = 20.dp)
                Text(
                    text = "${movie.displayRating()}/10",
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = formatVoteCount(movie.voteCount),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted,
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                SocialStat(
                    icon = { ThumbsUpIcon(tint = TextSecondary) },
                    count = formatSocialCount(movie.voteCount / 10),
                )
                SocialStat(
                    icon = {
                        HeartIcon(
                            tint = if (isSaved) com.kmp.cineverse.core.designsystem.HeartRed else TextSecondary,
                            filled = isSaved,
                        )
                    },
                    count = formatSocialCount(movie.voteCount / 100),
                    onClick = onToggleSaved,
                )
            }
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
            .clip(RoundedCornerShape(20.dp))
            .background(GlassWhite)
            .border(1.dp, GlassBorder, RoundedCornerShape(20.dp))
            .padding(horizontal = 14.dp, vertical = 8.dp),
    )
}

@Composable
private fun SocialStat(
    icon: @Composable () -> Unit,
    count: String,
    onClick: (() -> Unit)? = null,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = if (onClick != null) {
            Modifier
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onClick)
                .padding(4.dp)
        } else {
            Modifier
        },
    ) {
        icon()
        Text(
            text = count,
            style = MaterialTheme.typography.labelLarge,
            color = TextSecondary,
        )
    }
}

private fun formatReleaseDate(releaseDate: String): String {
    val parts = releaseDate.split("-")
    if (parts.size != 3) return releaseDate
    val months = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December",
    )
    val month = parts[1].toIntOrNull()?.let { months.getOrNull(it - 1) } ?: parts[1]
    val day = parts[2].toIntOrNull() ?: parts[2].toInt()
    return "$month $day, ${parts[0]}"
}

private fun estimateRuntime(movieId: String): String {
    val hash = movieId.hashCode().absoluteValue
    val hours = (hash % 2) + 1
    val minutes = (hash % 50) + 10
    return "${hours}h ${minutes}min"
}

private fun formatVoteCount(count: Int): String = when {
    count >= 1_000_000 -> "${count / 1_000_000}M votes"
    count >= 1_000 -> "${count / 1_000}k votes"
    else -> "$count votes"
}

private fun formatSocialCount(count: Int): String = when {
    count >= 1_000_000 -> "${count / 1_000_000}M"
    count >= 1_000 -> "${count / 1_000}k"
    else -> count.toString()
}
