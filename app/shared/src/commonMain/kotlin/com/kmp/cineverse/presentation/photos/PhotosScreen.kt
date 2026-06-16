package com.kmp.cineverse.presentation.photos

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.kmp.cineverse.core.designsystem.BackgroundDark
import com.kmp.cineverse.core.designsystem.TextSecondary
import com.kmp.cineverse.isWideLayoutPlatform
import com.kmp.cineverse.presentation.components.BackHeader
import com.kmp.cineverse.presentation.components.EllipsisText
import com.kmp.cineverse.presentation.components.EmptyState
import com.kmp.cineverse.presentation.components.ErrorState
import com.kmp.cineverse.presentation.components.GridSkeleton
import com.kmp.cineverse.presentation.components.LoadingState
import com.kmp.cineverse.presentation.components.SectionHeader
import com.kmp.cineverse.presentation.state.ContentDetailUiState
import com.kmp.cineverse.presentation.state.ContentListUiState
import com.kmp.cineverse.presentation.state.PhotoUiModel

@Composable
fun PhotosScreen(
    uiState: ContentListUiState<PhotoUiModel>,
    onPhotoClick: (String) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val columns = if (isWideLayoutPlatform) 4 else 2
    Column(modifier = modifier.fillMaxSize().background(BackgroundDark).statusBarsPadding()) {
        SectionHeader(title = "Photos", subtitle = "Gallery")
        when (uiState) {
            ContentListUiState.Loading -> GridSkeleton(columns = columns, itemHeight = 140)
            is ContentListUiState.Error -> ErrorState(uiState.message, onRetry)
            is ContentListUiState.Success -> {
                if (uiState.items.isEmpty()) EmptyState("No photos", "Gallery is empty.")
                else LazyVerticalStaggeredGrid(
                    columns = StaggeredGridCells.Fixed(columns),
                    contentPadding = PaddingValues(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalItemSpacing = 8.dp,
                    modifier = Modifier.fillMaxSize().padding(bottom = if (isWideLayoutPlatform) 16.dp else 88.dp),
                ) {
                    items(uiState.items, key = { it.id }) { photo ->
                        val ratio = 0.8f + (photo.id.hashCode() % 5) * 0.1f
                        AsyncImage(
                            model = photo.url,
                            contentDescription = photo.caption,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(ratio)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onPhotoClick(photo.id) },
                            contentScale = ContentScale.Crop,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PhotoViewerScreen(
    uiState: ContentDetailUiState<PhotoUiModel>,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize().background(BackgroundDark).statusBarsPadding()) {
        when (uiState) {
            ContentDetailUiState.Loading -> LoadingState()
            is ContentDetailUiState.Error -> ErrorState(uiState.message, onRetry)
            is ContentDetailUiState.Success -> {
                Column {
                    BackHeader("Photo", onBack)
                    AsyncImage(
                        model = uiState.item.url,
                        contentDescription = uiState.item.caption,
                        modifier = Modifier.fillMaxSize().padding(bottom = 72.dp),
                        contentScale = ContentScale.Fit,
                    )
                    EllipsisText(
                        text = uiState.item.caption,
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary,
                        modifier = Modifier.padding(20.dp),
                        maxLines = 4,
                    )
                }
            }
        }
    }
}
