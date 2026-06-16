package com.kmp.cineverse.presentation.games

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.kmp.cineverse.core.designsystem.AccentPurple
import com.kmp.cineverse.core.designsystem.BackgroundDark
import com.kmp.cineverse.core.designsystem.TextSecondary
import com.kmp.cineverse.isWideLayoutPlatform
import com.kmp.cineverse.presentation.components.BackHeader
import com.kmp.cineverse.presentation.components.ContentCard
import com.kmp.cineverse.presentation.components.EmptyState
import com.kmp.cineverse.presentation.components.ErrorState
import com.kmp.cineverse.presentation.components.GridSkeleton
import com.kmp.cineverse.presentation.components.LoadingState
import com.kmp.cineverse.presentation.components.SectionHeader
import com.kmp.cineverse.presentation.state.ContentDetailUiState
import com.kmp.cineverse.presentation.state.GameUiModel
import com.kmp.cineverse.presentation.state.formatRating

@Composable
fun GamesScreen(
    uiState: GamesUiState,
    onGameClick: (String) -> Unit,
    onLoadMore: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val columns = if (isWideLayoutPlatform) 4 else 1
    val gridState = rememberLazyGridState()
    val shouldLoadMore by remember {
        derivedStateOf {
            val info = gridState.layoutInfo
            val last = info.visibleItemsInfo.lastOrNull()?.index ?: 0
            last >= info.totalItemsCount - 4
        }
    }
    LaunchedEffect(shouldLoadMore) {
        if (shouldLoadMore && uiState.hasMore && !uiState.isLoadingMore) onLoadMore()
    }

    Column(modifier = modifier.fillMaxSize().background(BackgroundDark).statusBarsPadding()) {
        SectionHeader(title = "Games", subtitle = "Infinite scroll catalog")
        when {
            uiState.isLoading -> GridSkeleton(columns = if (isWideLayoutPlatform) 4 else 2)
            uiState.error != null && uiState.games.isEmpty() -> ErrorState(uiState.error, onRetry)
            uiState.games.isEmpty() -> EmptyState("No games", "No games found.")
            else -> LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                state = gridState,
                modifier = Modifier.fillMaxSize().padding(bottom = if (isWideLayoutPlatform) 16.dp else 88.dp),
            ) {
                items(uiState.games, key = { it.id }) { game ->
                    GameCard(game, onClick = { onGameClick(game.id) })
                }
                if (uiState.isLoadingMore) {
                    item {
                        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.Center) {
                            CircularProgressIndicator(color = AccentPurple)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GameCard(game: GameUiModel, onClick: () -> Unit) {
    ContentCard(modifier = Modifier.clickable(onClick = onClick)) {
        AsyncImage(
            model = game.imageUrl,
            contentDescription = game.name,
            modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(RoundedCornerShape(12.dp)),
            contentScale = ContentScale.Crop,
        )
        Text(game.name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
        Text("★ ${game.rating.formatRating()} · ${game.genres}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        Text(game.platforms, style = MaterialTheme.typography.labelSmall, color = AccentPurple)
    }
}

@Composable
fun GameDetailsScreen(
    uiState: ContentDetailUiState<com.kmp.cineverse.domain.games.Game>,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize().background(BackgroundDark).statusBarsPadding()) {
        BackHeader("Game", onBack)
        when (uiState) {
            ContentDetailUiState.Loading -> LoadingState()
            is ContentDetailUiState.Error -> ErrorState(uiState.message, onRetry)
            is ContentDetailUiState.Success -> {
                val game = uiState.item
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    AsyncImage(
                        model = game.backgroundImage,
                        contentDescription = game.name,
                        modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Crop,
                    )
                    Text(game.name, style = MaterialTheme.typography.headlineMedium)
                    Text("★ ${game.rating.formatRating()} · ${game.esrbRating}", style = MaterialTheme.typography.titleMedium)
                    Text("Genres: ${game.genres.joinToString()}", color = TextSecondary)
                    Text("Platforms: ${game.platforms.joinToString()}", color = TextSecondary)
                    Text("Released: ${game.released}", color = TextSecondary)
                    Text(game.description, style = MaterialTheme.typography.bodyLarge)
                    if (game.screenshots.isNotEmpty()) {
                        Text("Screenshots", style = MaterialTheme.typography.titleMedium)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(game.screenshots) { url ->
                                AsyncImage(
                                    model = url,
                                    contentDescription = null,
                                    modifier = Modifier.aspectRatio(16f / 9f).clip(RoundedCornerShape(8.dp)),
                                    contentScale = ContentScale.Crop,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
