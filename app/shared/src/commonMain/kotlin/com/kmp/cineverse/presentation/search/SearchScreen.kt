package com.kmp.cineverse.presentation.search

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import com.kmp.cineverse.presentation.components.BackIcon
import androidx.compose.material3.IconButton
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
import com.kmp.cineverse.core.designsystem.AccentPink
import com.kmp.cineverse.core.designsystem.BackgroundDark
import com.kmp.cineverse.core.designsystem.TextSecondary
import com.kmp.cineverse.isWideLayoutPlatform
import com.kmp.cineverse.presentation.components.CineVerseSearchField
import com.kmp.cineverse.presentation.components.MovieGridCard
import com.kmp.cineverse.presentation.compose.ComposeListKeys
import com.kmp.cineverse.presentation.compose.dedupeUiMoviesForCompose
import com.kmp.cineverse.presentation.state.SearchUiState

@Composable
fun SearchScreen(
    uiState: SearchUiState,
    onQueryChange: (String) -> Unit,
    onMovieClick: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var query by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDark),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
        ) {
            IconButton(onClick = onBack) {
                BackIcon(tint = AccentPink)
            }
            Text(
                text = "Search",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.align(Alignment.Center),
            )
        }

        CineVerseSearchField(
            query = query,
            onQueryChange = { newQuery ->
                query = newQuery
                onQueryChange(newQuery)
            },
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
        )

        when (uiState) {
            SearchUiState.Idle -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Search for your favorite movies",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary,
                    )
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
