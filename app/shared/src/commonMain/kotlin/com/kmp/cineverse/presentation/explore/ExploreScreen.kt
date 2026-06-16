package com.kmp.cineverse.presentation.explore

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import com.kmp.cineverse.presentation.components.UniformCardSizes
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kmp.cineverse.core.designsystem.AccentPurple
import com.kmp.cineverse.core.designsystem.BackgroundDark
import com.kmp.cineverse.presentation.components.ContentCard
import com.kmp.cineverse.presentation.components.EllipsisText
import com.kmp.cineverse.presentation.components.SectionHeader
import com.kmp.cineverse.presentation.navigation.AppSection
import com.kmp.cineverse.isWideLayoutPlatform

@Composable
fun ExploreScreen(
    onSectionSelected: (AppSection) -> Unit,
    onMovieSearchClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val sections = listOf(
        AppSection.Users to "Users",
        AppSection.Todos to "Todos",
        AppSection.Carts to "Carts",
        AppSection.Photos to "Photos",
        AppSection.Blogs to "Blogs",
        AppSection.GlobalSearch to "Global Search",
    )
    val columns = if (isWideLayoutPlatform) 3 else 2

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .statusBarsPadding(),
    ) {
        SectionHeader(title = "Explore", subtitle = "Discover more content modules")
        ContentCard(
            modifier = Modifier
                .fillMaxWidth()
                .height(UniformCardSizes.exploreTileHeight)
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .clickable(onClick = onMovieSearchClick),
        ) {
            EllipsisText(text = "Movie Discover", style = MaterialTheme.typography.titleMedium, color = AccentPurple, maxLines = 1)
            EllipsisText(
                text = "Search movies with filters & grid",
                style = MaterialTheme.typography.bodySmall,
                color = com.kmp.cineverse.core.designsystem.TextMuted,
                modifier = Modifier.padding(top = 6.dp),
                maxLines = 1,
            )
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize().padding(bottom = 88.dp),
        ) {
            items(sections) { (section, label) ->
                ContentCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(UniformCardSizes.exploreTileHeight)
                        .clickable { onSectionSelected(section) },
                ) {
                    EllipsisText(text = label, style = MaterialTheme.typography.titleMedium, color = AccentPurple, maxLines = 1)
                    EllipsisText(
                        text = "Browse $label",
                        style = MaterialTheme.typography.bodySmall,
                        color = com.kmp.cineverse.core.designsystem.TextMuted,
                        modifier = Modifier.padding(top = 6.dp),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
