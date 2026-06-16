package com.kmp.cineverse.presentation.navigation

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kmp.cineverse.core.CineVerseContainer
import com.kmp.cineverse.isWideLayoutPlatform
import com.kmp.cineverse.presentation.blogs.BlogDetailsScreen
import com.kmp.cineverse.presentation.blogs.BlogDetailsViewModel
import com.kmp.cineverse.presentation.blogs.BlogsScreen
import com.kmp.cineverse.presentation.blogs.BlogsViewModel
import com.kmp.cineverse.presentation.carts.CartsScreen
import com.kmp.cineverse.presentation.carts.CartsViewModel
import com.kmp.cineverse.presentation.components.AppNavigationShell
import com.kmp.cineverse.presentation.details.DetailsScreen
import com.kmp.cineverse.presentation.details.DetailsViewModel
import com.kmp.cineverse.presentation.explore.ExploreScreen
import com.kmp.cineverse.presentation.games.GameDetailsScreen
import com.kmp.cineverse.presentation.games.GameDetailsViewModel
import com.kmp.cineverse.presentation.games.GamesScreen
import com.kmp.cineverse.presentation.games.GamesViewModel
import com.kmp.cineverse.presentation.home.HomeScreen
import com.kmp.cineverse.presentation.home.HomeViewModel
import com.kmp.cineverse.presentation.jobs.JobDetailsScreen
import com.kmp.cineverse.presentation.jobs.JobDetailsViewModel
import com.kmp.cineverse.presentation.jobs.JobsScreen
import com.kmp.cineverse.presentation.jobs.JobsViewModel
import com.kmp.cineverse.presentation.photos.PhotoViewerScreen
import com.kmp.cineverse.presentation.photos.PhotoViewerViewModel
import com.kmp.cineverse.presentation.photos.PhotosScreen
import com.kmp.cineverse.presentation.photos.PhotosViewModel
import com.kmp.cineverse.presentation.products.ProductDetailsScreen
import com.kmp.cineverse.presentation.products.ProductDetailsViewModel
import com.kmp.cineverse.presentation.products.ProductsScreen
import com.kmp.cineverse.presentation.products.ProductsViewModel
import com.kmp.cineverse.presentation.saved.SavedMoviesStore
import com.kmp.cineverse.presentation.saved.SavedScreen
import com.kmp.cineverse.presentation.search.GlobalSearchScreen
import com.kmp.cineverse.presentation.search.GlobalSearchViewModel
import com.kmp.cineverse.presentation.search.SearchScreen
import com.kmp.cineverse.presentation.search.SearchViewModel
import androidx.compose.foundation.layout.Column
import com.kmp.cineverse.presentation.todos.TodosScreen
import com.kmp.cineverse.presentation.todos.TodosViewModel
import com.kmp.cineverse.presentation.users.UserDetailsScreen
import com.kmp.cineverse.presentation.users.UserDetailsViewModel
import com.kmp.cineverse.presentation.users.UsersScreen
import com.kmp.cineverse.presentation.users.UsersViewModel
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
    var selectedSection by rememberSaveable { mutableStateOf(AppSection.Movies) }
    var detailOverlay by remember { mutableStateOf<DetailOverlay?>(null) }
    var showSaved by rememberSaveable { mutableStateOf(false) }
    var showMovieSearch by rememberSaveable { mutableStateOf(false) }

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
        AppNavigationShell(
            selectedSection = selectedSection,
            onSectionSelected = { selectedSection = it },
            showBottomBar = detailOverlay == null && !showSaved && !showMovieSearch,
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                when (selectedSection) {
                    AppSection.Movies -> {
                        val viewModel = viewModel {
                            HomeViewModel(
                                getMoviesUseCase = container.getMoviesUseCase,
                                genreFilterUseCase = container.genreFilterUseCase,
                            )
                        }
                        val uiState by viewModel.uiState.collectAsState()
                        HomeScreen(
                            uiState = uiState,
                            onMovieClick = { detailOverlay = DetailOverlay.Movie(it) },
                            onCategorySelected = viewModel::selectCategory,
                            onLoadMore = viewModel::loadNextPage,
                            onRetry = viewModel::retry,
                            sharedTransitionScope = this@SharedTransitionLayout,
                            animatedVisibilityScope = null,
                        )
                    }

                    AppSection.Products -> {
                        val viewModel = viewModel { ProductsViewModel(container.getProductsUseCase) }
                        val uiState by viewModel.uiState.collectAsState()
                        ProductsScreen(
                            uiState = uiState,
                            onProductClick = { detailOverlay = DetailOverlay.Product(it) },
                            onRetry = viewModel::retry,
                            sharedTransitionScope = this@SharedTransitionLayout,
                        )
                    }

                    AppSection.Jobs -> {
                        val viewModel = viewModel { JobsViewModel(container.getJobsUseCase) }
                        val uiState by viewModel.uiState.collectAsState()
                        JobsScreen(
                            uiState = uiState,
                            onQueryChange = viewModel::onQueryChange,
                            onRemoteToggle = viewModel::onRemoteToggle,
                            onSortChange = viewModel::onSortChange,
                            onJobClick = { detailOverlay = DetailOverlay.Job(it) },
                            onRetry = viewModel::retry,
                        )
                    }

                    AppSection.Users -> {
                        val viewModel = viewModel { UsersViewModel(container.getUsersUseCase) }
                        val uiState by viewModel.uiState.collectAsState()
                        UsersScreen(
                            uiState = uiState,
                            onUserClick = { detailOverlay = DetailOverlay.User(it) },
                            onRetry = viewModel::retry,
                        )
                    }

                    AppSection.Todos -> {
                        val viewModel = viewModel { TodosViewModel(container.getTodosUseCase) }
                        val uiState by viewModel.uiState.collectAsState()
                        TodosScreen(
                            uiState = uiState,
                            onQueryChange = viewModel::onQueryChange,
                            onFilterChange = viewModel::onFilterChange,
                            onRetry = viewModel::retry,
                        )
                    }

                    AppSection.Carts -> {
                        val viewModel = viewModel { CartsViewModel(container.getCartsUseCase) }
                        val uiState by viewModel.uiState.collectAsState()
                        CartsScreen(uiState = uiState, onRetry = viewModel::retry)
                    }

                    AppSection.Photos -> {
                        val viewModel = viewModel { PhotosViewModel(container.getPhotosUseCase) }
                        val uiState by viewModel.uiState.collectAsState()
                        PhotosScreen(
                            uiState = uiState,
                            onPhotoClick = { detailOverlay = DetailOverlay.Photo(it) },
                            onRetry = viewModel::retry,
                        )
                    }

                    AppSection.Games -> {
                        val viewModel = viewModel { GamesViewModel(container.getGamesUseCase) }
                        val uiState by viewModel.uiState.collectAsState()
                        GamesScreen(
                            uiState = uiState,
                            onGameClick = { detailOverlay = DetailOverlay.Game(it) },
                            onLoadMore = viewModel::loadMore,
                            onRetry = viewModel::retry,
                        )
                    }

                    AppSection.Blogs -> {
                        val viewModel = viewModel { BlogsViewModel(container.getBlogsUseCase) }
                        val uiState by viewModel.uiState.collectAsState()
                        BlogsScreen(
                            uiState = uiState,
                            onBlogClick = { detailOverlay = DetailOverlay.Blog(it) },
                            onRetry = viewModel::retry,
                        )
                    }

                    AppSection.Explore -> {
                        ExploreScreen(
                            onSectionSelected = { selectedSection = it },
                            onMovieSearchClick = { showMovieSearch = true },
                        )
                    }

                    AppSection.GlobalSearch -> {
                        val viewModel = viewModel {
                            GlobalSearchViewModel(
                                globalSearchUseCase = container.globalSearchUseCase,
                                warmGlobalSearchCacheUseCase = container.warmGlobalSearchCacheUseCase,
                            )
                        }
                        val uiState by viewModel.uiState.collectAsState()
                        GlobalSearchScreen(
                            uiState = uiState,
                            onQueryChange = viewModel::onQueryChange,
                            onMovieClick = { detailOverlay = DetailOverlay.Movie(it) },
                            onProductClick = { detailOverlay = DetailOverlay.Product(it) },
                            onJobClick = { detailOverlay = DetailOverlay.Job(it) },
                            onGameClick = { detailOverlay = DetailOverlay.Game(it) },
                            onBlogClick = { detailOverlay = DetailOverlay.Blog(it) },
                            savedCount = savedMovies.size,
                            onSavedClick = { showSaved = true },
                            showProfile = !isWideLayoutPlatform,
                        )
                    }
                }

                if (showMovieSearch) {
                    val viewModel = viewModel {
                        SearchViewModel(
                            searchMoviesUseCase = container.searchMoviesUseCase,
                            warmSearchCacheUseCase = container.warmSearchCacheUseCase,
                        )
                    }
                    val uiState by viewModel.uiState.collectAsState()
                    Column(modifier = Modifier.fillMaxSize()) {
                        com.kmp.cineverse.presentation.components.BackHeader(
                            title = "Discover Movies",
                            onBack = { showMovieSearch = false },
                        )
                        SearchScreen(
                            uiState = uiState,
                            onQueryChange = viewModel::onQueryChange,
                            onMovieClick = {
                                showMovieSearch = false
                                detailOverlay = DetailOverlay.Movie(it)
                            },
                            isTabMode = true,
                        )
                    }
                }

                if (showSaved) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        com.kmp.cineverse.presentation.components.BackHeader(
                            title = "Saved",
                            onBack = { showSaved = false },
                        )
                        SavedScreen(
                            savedMovies = savedMovies,
                            onMovieClick = { detailOverlay = DetailOverlay.Movie(it) },
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }

                detailOverlay?.let { overlay ->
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
                                onBack = { detailOverlay = null },
                                onMovieClick = { detailOverlay = DetailOverlay.Movie(it) },
                                onRetry = viewModel::retry,
                                isSaved = savedMoviesStore.isSaved(overlay.id),
                                onToggleSaved = savedMoviesStore::toggle,
                                sharedTransitionScope = this@SharedTransitionLayout,
                                animatedVisibilityScope = null,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }

                        is DetailOverlay.User -> {
                            val viewModel = viewModel(key = overlay.id) {
                                UserDetailsViewModel(overlay.id, container.getUserDetailsUseCase)
                            }
                            val uiState by viewModel.uiState.collectAsState()
                            UserDetailsScreen(uiState, onBack = { detailOverlay = null }, onRetry = viewModel::retry, modifier = Modifier.fillMaxSize())
                        }

                        is DetailOverlay.Product -> {
                            val viewModel = viewModel(key = overlay.id) {
                                ProductDetailsViewModel(overlay.id, container.getProductDetailsUseCase)
                            }
                            val uiState by viewModel.uiState.collectAsState()
                            ProductDetailsScreen(uiState, onBack = { detailOverlay = null }, onRetry = viewModel::retry, modifier = Modifier.fillMaxSize())
                        }

                        is DetailOverlay.Photo -> {
                            val viewModel = viewModel(key = overlay.id) {
                                PhotoViewerViewModel(overlay.id, container.getPhotoDetailsUseCase)
                            }
                            val uiState by viewModel.uiState.collectAsState()
                            PhotoViewerScreen(uiState, onBack = { detailOverlay = null }, onRetry = viewModel::retry, modifier = Modifier.fillMaxSize())
                        }

                        is DetailOverlay.Job -> {
                            val viewModel = viewModel(key = overlay.id) {
                                JobDetailsViewModel(overlay.id, container.getJobDetailsUseCase)
                            }
                            val uiState by viewModel.uiState.collectAsState()
                            JobDetailsScreen(uiState, onBack = { detailOverlay = null }, onRetry = viewModel::retry, modifier = Modifier.fillMaxSize())
                        }

                        is DetailOverlay.Game -> {
                            val viewModel = viewModel(key = overlay.id) {
                                GameDetailsViewModel(overlay.id, container.getGameDetailsUseCase)
                            }
                            val uiState by viewModel.uiState.collectAsState()
                            GameDetailsScreen(uiState, onBack = { detailOverlay = null }, onRetry = viewModel::retry, modifier = Modifier.fillMaxSize())
                        }

                        is DetailOverlay.Blog -> {
                            val viewModel = viewModel(key = overlay.id) {
                                BlogDetailsViewModel(overlay.id, container.getBlogDetailsUseCase)
                            }
                            val uiState by viewModel.uiState.collectAsState()
                            BlogDetailsScreen(uiState, onBack = { detailOverlay = null }, onRetry = viewModel::retry, modifier = Modifier.fillMaxSize())
                        }
                    }
                }
            }
        }
    }
}
