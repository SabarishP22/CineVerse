package com.kmp.cineverse.presentation.search

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kmp.cineverse.core.designsystem.AccentPurple
import com.kmp.cineverse.core.designsystem.BackgroundDark
import com.kmp.cineverse.core.designsystem.TextSecondary
import com.kmp.cineverse.presentation.components.CineVerseSearchField
import com.kmp.cineverse.presentation.components.ContentCard
import com.kmp.cineverse.presentation.components.EmptyState
import com.kmp.cineverse.presentation.components.SectionHeader
import com.kmp.cineverse.presentation.profile.ProfileScreen
import com.kmp.cineverse.presentation.state.BlogUiModel
import com.kmp.cineverse.presentation.state.GameUiModel
import com.kmp.cineverse.presentation.state.JobUiModel
import com.kmp.cineverse.presentation.state.MovieUiModel
import com.kmp.cineverse.presentation.state.ProductUiModel

@Composable
fun GlobalSearchScreen(
    uiState: GlobalSearchUiState,
    onQueryChange: (String) -> Unit,
    onMovieClick: (String) -> Unit,
    onProductClick: (String) -> Unit,
    onJobClick: (String) -> Unit,
    onGameClick: (String) -> Unit,
    onBlogClick: (String) -> Unit,
    savedCount: Int,
    onSavedClick: () -> Unit,
    showProfile: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize().background(BackgroundDark).statusBarsPadding()) {
        if (showProfile) {
            ProfileScreen(
                savedCount = savedCount,
                onSavedClick = onSavedClick,
                modifier = Modifier.weight(0.4f),
            )
        }
        SectionHeader(title = if (showProfile) "Search" else "Global Search", subtitle = "Search across all content")
        CineVerseSearchField(
            query = uiState.query,
            onQueryChange = onQueryChange,
            placeholder = "Search movies, products, jobs...",
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        )
        if (uiState.isWarming || uiState.isSearching) {
            CircularProgressIndicator(color = AccentPurple, modifier = Modifier.padding(24.dp))
        }
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize().padding(bottom = if (showProfile) 0.dp else 88.dp),
        ) {
            if (uiState.isEmpty) {
                item { EmptyState("No results", "Try a different search term.") }
            }
            if (uiState.movies.isNotEmpty()) {
                item { GroupHeader("Movies") }
                items(uiState.movies, key = { "movie-${it.id}" }) { movie ->
                    SearchResultCard(movie.title, movie.overview) { onMovieClick(movie.id) }
                }
            }
            if (uiState.products.isNotEmpty()) {
                item { GroupHeader("Products") }
                items(uiState.products, key = { "product-${it.id}" }) { product ->
                    SearchResultCard(product.name, product.category) { onProductClick(product.id) }
                }
            }
            if (uiState.jobs.isNotEmpty()) {
                item { GroupHeader("Jobs") }
                items(uiState.jobs, key = { "job-${it.id}" }) { job ->
                    SearchResultCard(job.title, "${job.company} · ${job.location}") { onJobClick(job.id) }
                }
            }
            if (uiState.games.isNotEmpty()) {
                item { GroupHeader("Games") }
                items(uiState.games, key = { "game-${it.id}" }) { game ->
                    SearchResultCard(game.name, game.genres) { onGameClick(game.id) }
                }
            }
            if (uiState.blogs.isNotEmpty()) {
                item { GroupHeader("Blogs") }
                items(uiState.blogs, key = { "blog-${it.id}" }) { blog ->
                    SearchResultCard(blog.title, blog.summary) { onBlogClick(blog.id) }
                }
            }
        }
    }
}

@Composable
private fun GroupHeader(title: String) {
    Text(text = title, style = MaterialTheme.typography.titleLarge, color = AccentPurple, modifier = Modifier.padding(vertical = 4.dp))
}

@Composable
private fun SearchResultCard(title: String, subtitle: String, onClick: () -> Unit) {
    ContentCard(modifier = Modifier.clickable(onClick = onClick)) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 2, modifier = Modifier.padding(top = 4.dp))
    }
}
