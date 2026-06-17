package com.kmp.cineverse.presentation.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kmp.cineverse.core.CineVerseContainer
import com.kmp.cineverse.core.designsystem.BackgroundDark
import com.kmp.cineverse.presentation.blogs.BlogDetailsScreen
import com.kmp.cineverse.presentation.blogs.BlogDetailsViewModel
import com.kmp.cineverse.presentation.components.BackHeader
import com.kmp.cineverse.presentation.details.DetailsScreen
import com.kmp.cineverse.presentation.details.DetailsViewModel
import com.kmp.cineverse.presentation.jobs.JobDetailsScreen
import com.kmp.cineverse.presentation.jobs.JobDetailsViewModel
import com.kmp.cineverse.presentation.photos.PhotoViewerScreen
import com.kmp.cineverse.presentation.photos.PhotoViewerViewModel
import com.kmp.cineverse.presentation.products.ProductDetailScreen
import com.kmp.cineverse.presentation.products.ProductDetailsViewModel
import com.kmp.cineverse.presentation.saved.SavedMoviesStore
import com.kmp.cineverse.presentation.saved.SavedScreen
import com.kmp.cineverse.presentation.search.SearchScreen
import com.kmp.cineverse.presentation.search.SearchViewModel
import com.kmp.cineverse.presentation.users.UserDetailsScreen
import com.kmp.cineverse.presentation.users.UserDetailsViewModel

val DetailNavigationFadeSpring = spring<Float>(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = Spring.StiffnessMediumLow,
)

fun DetailOverlay.stableKey(): String = when (this) {
    is DetailOverlay.Movie -> "movie_$id"
    is DetailOverlay.User -> "user_$id"
    is DetailOverlay.Product -> "product_$id"
    is DetailOverlay.Photo -> "photo_$id"
    is DetailOverlay.Job -> "job_$id"
    is DetailOverlay.Blog -> "blog_$id"
}

@Composable
fun AnimatedDetailOverlay(
    overlay: DetailOverlay?,
    container: CineVerseContainer,
    savedMoviesStore: SavedMoviesStore,
    onBack: () -> Unit,
    onPhotoBack: (String) -> Unit,
    onPhotoPageChange: (String) -> Unit,
    onDetailOpen: (DetailOverlay) -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedContent(
        targetState = overlay,
        modifier = modifier,
        transitionSpec = {
            fadeIn(animationSpec = DetailNavigationFadeSpring) togetherWith
                fadeOut(animationSpec = DetailNavigationFadeSpring)
        },
        contentKey = { current -> current?.stableKey() },
        label = "detailOverlay",
    ) { current ->
        if (current != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(BackgroundDark),
            ) {
                DetailOverlayContent(
                    overlay = current,
                    container = container,
                    savedMoviesStore = savedMoviesStore,
                    onBack = onBack,
                    onPhotoBack = onPhotoBack,
                    onPhotoPageChange = onPhotoPageChange,
                    onDetailOpen = onDetailOpen,
                )
            }
        }
    }
}

@Composable
fun FadeNavigationOverlay(
    visible: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(animationSpec = DetailNavigationFadeSpring),
        exit = fadeOut(animationSpec = DetailNavigationFadeSpring),
    ) {
        content()
    }
}

@Composable
internal fun DetailOverlayContent(
    overlay: DetailOverlay,
    container: CineVerseContainer,
    savedMoviesStore: SavedMoviesStore,
    onBack: () -> Unit,
    onPhotoBack: (String) -> Unit,
    onPhotoPageChange: (String) -> Unit,
    onDetailOpen: (DetailOverlay) -> Unit,
) {
    when (overlay) {
        is DetailOverlay.Movie -> {
            val viewModel = viewModel(key = overlay.id) {
                DetailsViewModel(
                    movieId = overlay.id,
                    getMovieDetailsUseCase = container.getMovieDetailsUseCase,
                    getSimilarMoviesUseCase = container.getSimilarMoviesUseCase,
                )
            }
            val uiState by viewModel.uiState.collectAsState()
            DetailsScreen(
                uiState = uiState,
                onBack = onBack,
                onMovieClick = { onDetailOpen(DetailOverlay.Movie(it)) },
                onRetry = viewModel::retry,
                isSaved = savedMoviesStore.isSaved(overlay.id),
                onToggleSaved = savedMoviesStore::toggle,
                modifier = Modifier.fillMaxSize(),
            )
        }

        is DetailOverlay.User -> {
            val viewModel = viewModel(key = overlay.id) {
                UserDetailsViewModel(overlay.id, container.getUserDetailsUseCase)
            }
            val uiState by viewModel.uiState.collectAsState()
            UserDetailsScreen(
                uiState = uiState,
                onBack = onBack,
                onRetry = viewModel::retry,
                modifier = Modifier.fillMaxSize(),
            )
        }

        is DetailOverlay.Product -> {
            val viewModel = viewModel(key = overlay.id) {
                ProductDetailsViewModel(overlay.id, container.getProductDetailsUseCase)
            }
            val uiState by viewModel.uiState.collectAsState()
            ProductDetailScreen(
                uiState = uiState,
                productId = overlay.id,
                previewProduct = overlay.preview,
                onBack = onBack,
                onRetry = viewModel::retry,
                modifier = Modifier.fillMaxSize(),
            )
        }

        is DetailOverlay.Photo -> {
            val viewModel = viewModel(key = overlay.id) {
                PhotoViewerViewModel(
                    initialPhotoId = overlay.id,
                    gallery = overlay.gallery,
                    getPhotoDetailsUseCase = container.getPhotoDetailsUseCase,
                )
            }
            val uiState by viewModel.uiState.collectAsState()
            PhotoViewerScreen(
                uiState = uiState,
                onBack = onPhotoBack,
                onCurrentPhotoChange = onPhotoPageChange,
                onRetry = viewModel::retry,
                modifier = Modifier.fillMaxSize(),
            )
        }

        is DetailOverlay.Job -> {
            val viewModel = viewModel(key = overlay.id) {
                JobDetailsViewModel(overlay.id, container.getJobDetailsUseCase)
            }
            val uiState by viewModel.uiState.collectAsState()
            JobDetailsScreen(
                uiState = uiState,
                onBack = onBack,
                onRetry = viewModel::retry,
                modifier = Modifier.fillMaxSize(),
            )
        }

        is DetailOverlay.Blog -> {
            val viewModel = viewModel(key = overlay.id) {
                BlogDetailsViewModel(overlay.id, container.getBlogDetailsUseCase)
            }
            val uiState by viewModel.uiState.collectAsState()
            BlogDetailsScreen(
                uiState = uiState,
                onBack = onBack,
                onRetry = viewModel::retry,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
internal fun MovieSearchOverlay(
    visible: Boolean,
    container: CineVerseContainer,
    onBack: () -> Unit,
    onMovieClick: (String) -> Unit,
) {
    FadeNavigationOverlay(
        visible = visible,
        modifier = Modifier.fillMaxSize(),
    ) {
        val viewModel = viewModel {
            SearchViewModel(
                searchMoviesUseCase = container.searchMoviesUseCase,
                warmSearchCacheUseCase = container.warmSearchCacheUseCase,
            )
        }
        val uiState by viewModel.uiState.collectAsState()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundDark),
        ) {
            BackHeader(
                title = "Discover Movies",
                onBack = onBack,
            )
            SearchScreen(
                uiState = uiState,
                onQueryChange = viewModel::onQueryChange,
                onMovieClick = onMovieClick,
                isTabMode = true,
            )
        }
    }
}

@Composable
internal fun SavedMoviesOverlay(
    visible: Boolean,
    savedMovies: List<com.kmp.cineverse.presentation.state.MovieUiModel>,
    onBack: () -> Unit,
    onMovieClick: (String) -> Unit,
) {
    FadeNavigationOverlay(
        visible = visible,
        modifier = Modifier.fillMaxSize(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundDark),
        ) {
            BackHeader(
                title = "Saved",
                onBack = onBack,
            )
            SavedScreen(
                savedMovies = savedMovies,
                onMovieClick = onMovieClick,
                modifier = Modifier.fillMaxSize(),
                showTitle = false,
            )
        }
    }
}
