package com.kmp.cineverse.presentation.photos

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.kmp.cineverse.core.designsystem.BackgroundDark
import com.kmp.cineverse.core.designsystem.CardDark
import com.kmp.cineverse.core.designsystem.GlassBorder
import com.kmp.cineverse.core.designsystem.TextPrimary
import com.kmp.cineverse.core.designsystem.TextSecondary
import com.kmp.cineverse.isWideLayoutPlatform
import com.kmp.cineverse.presentation.components.BackHeader
import com.kmp.cineverse.presentation.components.ChevronLeftIcon
import com.kmp.cineverse.presentation.components.ChevronRightIcon
import com.kmp.cineverse.presentation.components.EllipsisText
import com.kmp.cineverse.presentation.components.EmptyState
import com.kmp.cineverse.presentation.components.ErrorState
import com.kmp.cineverse.presentation.components.GridSkeleton
import com.kmp.cineverse.presentation.components.LoadingState
import com.kmp.cineverse.presentation.components.ScreenHeader
import com.kmp.cineverse.presentation.components.photoBackdropBlur
import com.kmp.cineverse.presentation.platform.PlatformBackHandler
import com.kmp.cineverse.presentation.state.ContentListUiState
import com.kmp.cineverse.presentation.state.PhotoUiModel
import kotlinx.coroutines.launch

@Composable
fun PhotosScreen(
    uiState: ContentListUiState<PhotoUiModel>,
    onPhotoClick: (String) -> Unit,
    onRetry: () -> Unit,
    scrollToPhotoId: String? = null,
    onScrollToPhotoConsumed: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val columns = if (isWideLayoutPlatform) 4 else 2
    val gridState = rememberLazyStaggeredGridState()

    LaunchedEffect(scrollToPhotoId, uiState) {
        val targetId = scrollToPhotoId ?: return@LaunchedEffect
        val items = (uiState as? ContentListUiState.Success)?.items ?: return@LaunchedEffect
        val index = items.indexOfFirst { it.id == targetId }
        if (index >= 0) {
            gridState.animateScrollToItem(index)
        }
        onScrollToPhotoConsumed()
    }

    Column(modifier = modifier.fillMaxSize().background(BackgroundDark)) {
        ScreenHeader(title = "Photos", subtitle = "Gallery")
        when (uiState) {
            ContentListUiState.Loading -> GridSkeleton(columns = columns, itemHeight = 140)
            is ContentListUiState.Error -> ErrorState(uiState.message, onRetry)
            is ContentListUiState.Success -> {
                if (uiState.items.isEmpty()) EmptyState("No photos", "Gallery is empty.")
                else LazyVerticalStaggeredGrid(
                    state = gridState,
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PhotoViewerScreen(
    uiState: PhotoGalleryUiState,
    onBack: (currentPhotoId: String) -> Unit,
    onRetry: () -> Unit,
    onCurrentPhotoChange: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        when (uiState) {
            PhotoGalleryUiState.Loading -> Box(Modifier.fillMaxSize().background(BackgroundDark)) { LoadingState() }
            is PhotoGalleryUiState.Error -> Box(Modifier.fillMaxSize().background(BackgroundDark)) {
                ErrorState(uiState.message, onRetry)
            }
            is PhotoGalleryUiState.Ready -> {
                val photos = uiState.photos
                if (photos.isEmpty()) {
                    ErrorState("Photo not found", onRetry)
                } else {
                    val pagerState = rememberPagerState(
                        initialPage = uiState.initialIndex.coerceIn(0, photos.lastIndex),
                        pageCount = { photos.size },
                    )
                    val scope = rememberCoroutineScope()
                    val currentPhoto by remember {
                        derivedStateOf {
                            photos[pagerState.currentPage.coerceIn(0, photos.lastIndex)]
                        }
                    }

                    LaunchedEffect(currentPhoto.id) {
                        onCurrentPhotoChange(currentPhoto.id)
                    }

                    PlatformBackHandler(enabled = true) {
                        onBack(currentPhoto.id)
                    }

                    Box(modifier = Modifier.fillMaxSize()) {
                        Crossfade(
                            targetState = currentPhoto.url,
                            modifier = Modifier.fillMaxSize(),
                            label = "photoBackdrop",
                        ) { imageUrl ->
                            PhotoViewerBlurredBackdrop(imageUrl = imageUrl)
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                                .align(Alignment.TopCenter)
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            BackgroundDark.copy(alpha = 0.82f),
                                            Color.Transparent,
                                        ),
                                    ),
                                ),
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                                .align(Alignment.BottomCenter)
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            BackgroundDark.copy(alpha = 0.78f),
                                        ),
                                    ),
                                ),
                        )

                        Column(modifier = Modifier.fillMaxSize()) {
                            BackHeader(
                                title = "Photo",
                                onBack = { onBack(currentPhoto.id) },
                                solidBackground = false,
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                            ) {
                                HorizontalPager(
                                    state = pagerState,
                                    modifier = Modifier.fillMaxSize(),
                                    key = { page -> photos[page].id },
                                ) { page ->
                                    AsyncImage(
                                        model = photos[page].url,
                                        contentDescription = photos[page].caption,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Fit,
                                    )
                                }

                                if (isWideLayoutPlatform && photos.size > 1) {
                                    PhotoViewerNavButton(
                                        enabled = pagerState.currentPage > 0,
                                        onClick = {
                                            scope.launch {
                                                pagerState.animateScrollToPage(pagerState.currentPage - 1)
                                            }
                                        },
                                        modifier = Modifier
                                            .align(Alignment.CenterStart)
                                            .padding(start = 16.dp),
                                    ) {
                                        ChevronLeftIcon(tint = TextPrimary, size = 22.dp)
                                    }

                                    PhotoViewerNavButton(
                                        enabled = pagerState.currentPage < photos.lastIndex,
                                        onClick = {
                                            scope.launch {
                                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                            }
                                        },
                                        modifier = Modifier
                                            .align(Alignment.CenterEnd)
                                            .padding(end = 16.dp),
                                    ) {
                                        ChevronRightIcon(tint = TextPrimary, size = 22.dp)
                                    }
                                }
                            }
                            EllipsisText(
                                text = currentPhoto.caption,
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextPrimary,
                                modifier = Modifier.padding(20.dp),
                                maxLines = 4,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PhotoViewerBlurredBackdrop(
    imageUrl: String,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        AsyncImage(
            model = imageUrl,
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .photoBackdropBlur(),
            contentScale = ContentScale.Crop,
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundDark.copy(alpha = 0.48f)),
        )
    }
}

@Composable
private fun PhotoViewerNavButton(
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(CardDark.copy(alpha = if (enabled) 0.92f else 0.45f))
            .border(1.dp, GlassBorder, CircleShape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}
