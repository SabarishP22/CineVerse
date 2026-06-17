package com.kmp.cineverse.presentation.search

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import com.kmp.cineverse.presentation.components.screenTopHorizontalInsets
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kmp.cineverse.core.designsystem.AccentPurple
import com.kmp.cineverse.core.designsystem.BackgroundDark
import com.kmp.cineverse.core.designsystem.TextSecondary
import com.kmp.cineverse.isWideLayoutPlatform
import com.kmp.cineverse.presentation.components.CineVerseSearchField
import com.kmp.cineverse.presentation.components.DiscoverIcon
import com.kmp.cineverse.presentation.components.MovieGridCard
import com.kmp.cineverse.presentation.compose.ComposeListKeys
import com.kmp.cineverse.presentation.compose.dedupeUiMoviesForCompose
import com.kmp.cineverse.presentation.state.SearchUiState

@Composable
fun SearchScreen(
    uiState: SearchUiState,
    onQueryChange: (String) -> Unit,
    onMovieClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    isTabMode: Boolean = false,
    onBack: (() -> Unit)? = null,
) {
    var query by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDark),
    ) {
        if (!isTabMode) {
            Text(
                text = "Discover",
                style = MaterialTheme.typography.displayMedium,
                modifier = Modifier
                    .fillMaxWidth()
                    .screenTopHorizontalInsets()
                    .padding(bottom = 8.dp),
            )
        }

        CineVerseSearchField(
            query = query,
            onQueryChange = { newQuery ->
                query = newQuery
                onQueryChange(newQuery)
            },
            modifier = Modifier.padding(
                horizontal = 10.dp,
                vertical = if (isTabMode) 8.dp else 8.dp,
            ),
        )

        when (uiState) {
            SearchUiState.Idle -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        DiscoverIcon(tint = AccentPurple.copy(alpha = 0.5f), size = 64.dp)
                        Text(
                            text = "Search for your favorite movies",
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextSecondary,
                            modifier = Modifier.padding(top = 16.dp),
                        )
                    }
                }
            }

            SearchUiState.Empty -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "No movies found",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary,
                    )
                }
            }

            is SearchUiState.Results -> {
                val uniqueMovies = remember(uiState.movies) {
                    uiState.movies.dedupeUiMoviesForCompose(screen = "SearchScreen", scope = "search_grid")
                }

                val gridColumns = if (isWideLayoutPlatform) 4 else 2

                LazyVerticalGrid(
                    columns = GridCells.Fixed(gridColumns),
                    contentPadding = PaddingValues(20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    itemsIndexed(
                        items = uniqueMovies,
                        key = { index, movie -> ComposeListKeys.lazyItemKey("search_grid", movie.id, index) },
                    ) { _, movie ->
                        MovieGridCard(
                            movie = movie,
                            onClick = { onMovieClick(movie.id) },
                        )
                    }
                }
            }
        }
    }
}
