package com.kmp.cineverse.presentation.navigation

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.kmp.cineverse.core.CineVerseContainer
import com.kmp.cineverse.presentation.details.DetailsScreen
import com.kmp.cineverse.presentation.details.DetailsViewModel
import com.kmp.cineverse.presentation.home.HomeScreen
import com.kmp.cineverse.presentation.home.HomeViewModel
import com.kmp.cineverse.presentation.search.SearchScreen
import com.kmp.cineverse.presentation.search.SearchViewModel

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun CineVerseNavGraph(
    container: CineVerseContainer,
    modifier: Modifier = Modifier,
) {
    val navController = rememberNavController()

    SharedTransitionLayout(modifier = modifier) {
        NavHost(
            navController = navController,
            startDestination = HomeRoute,
            enterTransition = {
                fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) +
                    slideInHorizontally(
                        initialOffsetX = { it / 4 },
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    )
            },
            exitTransition = {
                fadeOut(spring(stiffness = Spring.StiffnessMediumLow)) +
                    slideOutHorizontally(
                        targetOffsetX = { -it / 4 },
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    )
            },
            popEnterTransition = {
                fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) +
                    slideInHorizontally(
                        initialOffsetX = { -it / 4 },
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    )
            },
            popExitTransition = {
                fadeOut(spring(stiffness = Spring.StiffnessMediumLow)) +
                    slideOutHorizontally(
                        targetOffsetX = { it / 4 },
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    )
            },
        ) {
            composable<HomeRoute> {
                val viewModel = viewModel {
                    HomeViewModel(
                        getMoviesUseCase = container.getMoviesUseCase,
                        filterMoviesByGenreUseCase = container.filterMoviesByGenreUseCase,
                    )
                }
                val uiState by viewModel.uiState.collectAsState()

                HomeScreen(
                    uiState = uiState,
                    onMovieClick = { movieId ->
                        navController.navigate(DetailsRoute(movieId))
                    },
                    onSearchClick = {
                        navController.navigate(SearchRoute)
                    },
                    onCategorySelected = viewModel::selectCategory,
                    onLoadMore = viewModel::loadNextPage,
                    onRetry = viewModel::retry,
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = this,
                )
            }

            composable<DetailsRoute> { backStackEntry ->
                val route = backStackEntry.toRoute<DetailsRoute>()
                val viewModel = viewModel(key = route.movieId) {
                    DetailsViewModel(
                        movieId = route.movieId,
                        getMovieDetailsUseCase = container.getMovieDetailsUseCase,
                        getSimilarMoviesUseCase = container.getSimilarMoviesUseCase,
                    )
                }
                val uiState by viewModel.uiState.collectAsState()

                DetailsScreen(
                    uiState = uiState,
                    onBack = { navController.navigateUp() },
                    onMovieClick = { movieId ->
                        navController.navigate(DetailsRoute(movieId))
                    },
                    onRetry = viewModel::retry,
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = this,
                )
            }

            composable<SearchRoute> {
                val viewModel = viewModel {
                    SearchViewModel(
                        searchMoviesUseCase = container.searchMoviesUseCase,
                        getMoviesUseCase = container.getMoviesUseCase,
                    )
                }
                val uiState by viewModel.uiState.collectAsState()

                SearchScreen(
                    uiState = uiState,
                    onQueryChange = viewModel::onQueryChange,
                    onMovieClick = { movieId ->
                        navController.navigate(DetailsRoute(movieId)) {
                            popUpTo(HomeRoute) { inclusive = false }
                        }
                    },
                    onBack = { navController.navigateUp() },
                )
            }
        }
    }
}
