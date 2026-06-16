package com.kmp.cineverse.presentation.navigation

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kmp.cineverse.core.CineVerseContainer
import com.kmp.cineverse.presentation.components.BottomNavTab
import com.kmp.cineverse.presentation.components.GlassBottomBar
import com.kmp.cineverse.presentation.details.DetailsScreen
import com.kmp.cineverse.presentation.details.DetailsViewModel
import com.kmp.cineverse.presentation.home.HomeScreen
import com.kmp.cineverse.presentation.home.HomeViewModel
import com.kmp.cineverse.presentation.profile.ProfileScreen
import com.kmp.cineverse.presentation.saved.SavedMoviesStore
import com.kmp.cineverse.presentation.saved.SavedScreen
import com.kmp.cineverse.presentation.search.SearchScreen
import com.kmp.cineverse.presentation.search.SearchViewModel
import com.kmp.cineverse.presentation.welcome.WelcomeScreen
import com.kmp.cineverse.presentation.welcome.WelcomeViewModel

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun CineVerseNavGraph(
    container: CineVerseContainer,
    savedMoviesStore: SavedMoviesStore,
    modifier: Modifier = Modifier,
) {
    var hasCompletedWelcome by rememberSaveable { mutableStateOf(false) }
    var selectedTab by rememberSaveable { mutableStateOf(BottomNavTab.Home) }
    var detailsMovieId by rememberSaveable { mutableStateOf<String?>(null) }

    val savedMovies by savedMoviesStore.savedMovies.collectAsState()

    if (!hasCompletedWelcome) {
        val welcomeViewModel = viewModel {
            WelcomeViewModel(getMoviesUseCase = container.getMoviesUseCase)
        }
        val posterUrls by welcomeViewModel.posterUrls.collectAsState()

        WelcomeScreen(
            posterUrls = posterUrls,
            onGetStarted = { hasCompletedWelcome = true },
            modifier = modifier,
        )
        return
    }

    SharedTransitionLayout(modifier = modifier) {
        Box(modifier = Modifier.fillMaxSize()) {
            when (selectedTab) {
                BottomNavTab.Home -> {
                    val viewModel = viewModel {
                        HomeViewModel(
                            getMoviesUseCase = container.getMoviesUseCase,
                            genreFilterUseCase = container.genreFilterUseCase,
                        )
                    }
                    val uiState by viewModel.uiState.collectAsState()

                    HomeScreen(
                        uiState = uiState,
                        onMovieClick = { movieId -> detailsMovieId = movieId },
                        onCategorySelected = viewModel::selectCategory,
                        onLoadMore = viewModel::loadNextPage,
                        onRetry = viewModel::retry,
                        sharedTransitionScope = this@SharedTransitionLayout,
                        animatedVisibilityScope = null,
                    )
                }

                BottomNavTab.Discover -> {
                    val viewModel = viewModel {
                        SearchViewModel(
                            searchMoviesUseCase = container.searchMoviesUseCase,
                            warmSearchCacheUseCase = container.warmSearchCacheUseCase,
                        )
                    }
                    val uiState by viewModel.uiState.collectAsState()

                    SearchScreen(
                        uiState = uiState,
                        onQueryChange = viewModel::onQueryChange,
                        onMovieClick = { movieId -> detailsMovieId = movieId },
                        isTabMode = true,
                    )
                }

                BottomNavTab.Saved -> {
                    SavedScreen(
                        savedMovies = savedMovies,
                        onMovieClick = { movieId -> detailsMovieId = movieId },
                    )
                }

                BottomNavTab.Profile -> {
                    ProfileScreen(savedCount = savedMovies.size)
                }
            }

            if (detailsMovieId == null) {
                GlassBottomBar(
                    selectedTab = selectedTab,
                    onTabSelected = { selectedTab = it },
                    modifier = Modifier.align(Alignment.BottomCenter),
                )
            }

            detailsMovieId?.let { movieId ->
                val viewModel = viewModel(key = movieId) {
                    DetailsViewModel(
                        movieId = movieId,
                        getMovieDetailsUseCase = container.getMovieDetailsUseCase,
                        getSimilarMoviesUseCase = container.getSimilarMoviesUseCase,
                    )
                }
                val uiState by viewModel.uiState.collectAsState()
                val isSaved = savedMoviesStore.isSaved(movieId)

                DetailsScreen(
                    uiState = uiState,
                    onBack = { detailsMovieId = null },
                    onMovieClick = { newId -> detailsMovieId = newId },
                    onRetry = viewModel::retry,
                    isSaved = isSaved,
                    onToggleSaved = savedMoviesStore::toggle,
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = null,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}
