package com.kmp.cineverse.presentation.components

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.kmp.cineverse.core.designsystem.AccentPurple
import com.kmp.cineverse.core.designsystem.BackgroundDark
import com.kmp.cineverse.core.designsystem.GlassBorder
import com.kmp.cineverse.core.designsystem.GlassWhite
import com.kmp.cineverse.core.designsystem.HeroBannerBottomGradient
import com.kmp.cineverse.core.designsystem.HeroBannerLeftGradient
import com.kmp.cineverse.core.designsystem.RatingGold
import com.kmp.cineverse.core.designsystem.TextMuted
import com.kmp.cineverse.isWideLayoutPlatform
import com.kmp.cineverse.presentation.compose.ComposeListKeys
import com.kmp.cineverse.presentation.state.MovieUiModel
import com.kmp.cineverse.presentation.state.contentTypeLabel
import com.kmp.cineverse.presentation.state.displayRating
import com.kmp.cineverse.presentation.state.displayYear
import com.kmp.cineverse.presentation.state.estimateSeasonCount

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun StreamingHeroBanner(
    movie: MovieUiModel,
    onPlayClick: () -> Unit,
    onMovieClick: () -> Unit,
    modifier: Modifier = Modifier,
    ranking: Int? = 1,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: androidx.compose.animation.AnimatedVisibilityScope? = null,
) {
    val heroHeight = if (isWideLayoutPlatform) 420.dp else 480.dp

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(heroHeight)
            .clickable(onClick = onMovieClick),
    ) {
        AsyncImage(
            model = movie.backdropUrl ?: movie.posterUrl,
            contentDescription = movie.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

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

        Column(
            modifier = Modifier
                .align(if (isWideLayoutPlatform) Alignment.CenterStart else Alignment.BottomStart)
                .padding(
                    horizontal = if (isWideLayoutPlatform) 48.dp else 20.dp,
                    vertical = if (isWideLayoutPlatform) 32.dp else 24.dp,
                )
                .fillMaxWidth(if (isWideLayoutPlatform) 0.55f else 1f),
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
                    Text("C", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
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
                style = if (isWideLayoutPlatform) {
                    MaterialTheme.typography.displayLarge
                } else {
                    MaterialTheme.typography.displayMedium
                },
                color = Color.White,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = titleModifier,
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StreamingMetaChip(movie.displayYear())
                StreamingMetaChip(movie.estimateSeasonCount())
                StreamingMetaChip(movie.contentTypeLabel())
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(GlassWhite)
                        .border(1.dp, GlassBorder, RoundedCornerShape(20.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    StarIcon(tint = RatingGold, size = 14.dp)
                    Text(
                        text = movie.displayRating(),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                    )
                }
            }

            if (ranking != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text("📺", style = MaterialTheme.typography.labelMedium)
                    Text(
                        text = "#$ranking in TV Shows Today",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White.copy(alpha = 0.85f),
                    )
                }
            }

            if (!isWideLayoutPlatform) {
                Text(
                    text = movie.overview,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.75f),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(28.dp))
                        .background(Color.White)
                        .clickable(onClick = onPlayClick)
                        .padding(horizontal = 24.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PlayIcon(tint = BackgroundDark, iconSize = 18.dp)
                    Text(
                        text = "Play",
                        style = MaterialTheme.typography.titleMedium,
                        color = BackgroundDark,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(28.dp))
                        .background(GlassWhite)
                        .border(1.dp, GlassBorder, RoundedCornerShape(28.dp))
                        .clickable(onClick = onMovieClick)
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text("i", style = MaterialTheme.typography.titleMedium, color = Color.White)
                    Text(
                        text = "More Info",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                    )
                }
            }
        }
    }
}

@Composable
private fun StreamingMetaChip(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = TextMuted,
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(GlassWhite)
            .border(1.dp, GlassBorder, RoundedCornerShape(20.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp),
    )
}

@Composable
fun StreamingActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = true,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .background(if (primary) Color.White else GlassWhite)
            .then(if (!primary) Modifier.border(1.dp, GlassBorder, RoundedCornerShape(28.dp)) else Modifier)
            .clickable(onClick = onClick)
            .padding(horizontal = if (primary) 28.dp else 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (primary) {
            PlayIcon(tint = BackgroundDark, iconSize = 20.dp)
        } else {
            Text("i", style = MaterialTheme.typography.titleMedium, color = Color.White)
        }
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            color = if (primary) BackgroundDark else Color.White,
            fontWeight = if (primary) FontWeight.SemiBold else FontWeight.Normal,
        )
    }
}

@Composable
fun StreamingCircleButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(GlassWhite)
            .border(1.dp, GlassBorder, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = label, style = MaterialTheme.typography.titleMedium, color = Color.White)
    }
}

@Composable
fun SeasonTabRow(
    seasons: List<String>,
    selectedIndex: Int,
    onSeasonSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        seasons.forEachIndexed { index, label ->
            val isSelected = index == selectedIndex
            Column(
                modifier = Modifier
                    .clickable { onSeasonSelected(index) }
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = label,
                    style = if (isSelected) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyLarge,
                    color = if (isSelected) Color.White else TextMuted,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .width(if (isSelected) 40.dp else 0.dp)
                        .height(3.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(if (isSelected) Color.White else Color.Transparent),
                )
            }
        }
    }
}

@Composable
fun EpisodeCarousel(
    episodes: List<com.kmp.cineverse.presentation.state.EpisodeUiModel>,
    onEpisodeClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    androidx.compose.foundation.lazy.LazyRow(
        modifier = modifier,
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(
            count = episodes.size,
            key = { episodes[it].id },
        ) { index ->
            val episode = episodes[index]
            EpisodeCard(episode = episode, onClick = { onEpisodeClick(episode.id) })
        }
    }
}

@Composable
private fun EpisodeCard(
    episode: com.kmp.cineverse.presentation.state.EpisodeUiModel,
    onClick: () -> Unit,
) {
    val cardWidth = if (isWideLayoutPlatform) 220.dp else 180.dp

    Column(
        modifier = Modifier
            .width(cardWidth)
            .clickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (isWideLayoutPlatform) 124.dp else 100.dp)
                .clip(RoundedCornerShape(8.dp)),
        ) {
            AsyncImage(
                model = episode.thumbnailUrl,
                contentDescription = episode.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
                    .size(18.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(AccentPurple),
                contentAlignment = Alignment.Center,
            ) {
                Text("C", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
            }
            if (episode.progress > 0f) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(Color.White.copy(alpha = 0.2f)),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(episode.progress)
                            .height(3.dp)
                            .background(AccentPurple),
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = episode.title,
            style = MaterialTheme.typography.labelMedium,
            color = Color.White.copy(alpha = 0.85f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
