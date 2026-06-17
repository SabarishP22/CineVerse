package com.kmp.cineverse.presentation.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kmp.cineverse.core.CineVerseContainer
import com.kmp.cineverse.core.designsystem.BackgroundDark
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
import com.kmp.cineverse.presentation.products.ProductDetailScreen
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
import com.kmp.cineverse.presentation.platform.PlatformBackHandler

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun CineVerseNavGraph(
    container: CineVerseContainer,
    savedMoviesStore: SavedMoviesStore,
    onExitApp: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var hasCompletedWelcome by rememberSaveable { mutableStateOf(false) }
    var selectedSection by rememberSaveable { mutableStateOf(AppSection.Movies) }
    var detailOverlay by remember { mutableStateOf<DetailOverlay?>(null) }
    var showSaved by rememberSaveable { mutableStateOf(false) }
    var showMovieSearch by rememberSaveable { mutableStateOf(false) }
    var showJobsFilters by remember { mutableStateOf(false) }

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

    LaunchedEffect(selectedSection) {
        if (selectedSection != AppSection.Jobs) {
            showJobsFilters = false
        }
    }

    val openDetailOverlay: (DetailOverlay) -> Unit = { detailOverlay = it }

    val closeDetailOverlay: () -> Unit = { detailOverlay = null }

    val handleBack: () -> Unit = {
        val action = resolveNavigationBackAction(
            detailOverlay = detailOverlay,
            showMovieSearch = showMovieSearch,
            showSaved = showSaved,
            selectedSection = selectedSection,
        )
        applyNavigationBackAction(
            action = action,
            onDetailClose = closeDetailOverlay,
            onShowMovieSearchChange = { showMovieSearch = it },
            onShowSavedChange = { showSaved = it },
            onSectionSelected = { selectedSection = it },
            onExitApp = onExitApp,
        )
    }

    PlatformBackHandler(enabled = true, onBack = handleBack)

    SharedTransitionLayout(modifier = modifier) {
        var detailAnimatedScope by remember { mutableStateOf<androidx.compose.animation.AnimatedVisibilityScope?>(null) }

        AppNavigationShell(
            selectedSection = selectedSection,
            onSectionSelected = { selectedSection = it },
            showBottomBar = detailOverlay == null && !showSaved && !showMovieSearch && !showJobsFilters,
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                MainShellContent(
                    container = container,
                    selectedSection = selectedSection,
                    onSectionSelected = { selectedSection = it },
                    savedMovies = savedMovies,
                    savedMoviesStore = savedMoviesStore,
                    showMovieSearch = showMovieSearch,
                    onShowMovieSearchChange = { showMovieSearch = it },
                    showSaved = showSaved,
                    onShowSavedChange = { showSaved = it },
                    onJobsFiltersVisibilityChange = { showJobsFilters = it },
                    onDetailOpen = openDetailOverlay,
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = detailAnimatedScope,
                )

                AnimatedVisibility(
                    visible = detailOverlay != null,
                    modifier = Modifier
                        .fillMaxSize()
                        .zIndex(1f),
                    enter = fadeIn(
                        animationSpec = spring(
                            dampingRatio = 0.85f,
                            stiffness = Spring.StiffnessLow,
                        ),
                        initialAlpha = 0.92f,
                    ) + slideInVertically(
                        animationSpec = spring(
                            dampingRatio = 0.85f,
                            stiffness = Spring.StiffnessLow,
                        ),
                        initialOffsetY = { it / 12 },
                    ),
                    exit = fadeOut(
                        animationSpec = spring(
                            dampingRatio = 0.85f,
                            stiffness = Spring.StiffnessLow,
                        ),
                    ) + slideOutVertically(
                        animationSpec = spring(
                            dampingRatio = 0.85f,
                            stiffness = Spring.StiffnessLow,
                        ),
                        targetOffsetY = { it / 12 },
                    ),
                ) {
                    SideEffect { detailAnimatedScope = this@AnimatedVisibility }
                    Box(
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        detailOverlay?.let { overlay ->
                            DetailOverlayContent(
                                overlay = overlay,
                                container = container,
                                savedMoviesStore = savedMoviesStore,
                                onBack = closeDetailOverlay,
                                onDetailOpen = openDetailOverlay,
                                sharedTransitionScope = this@SharedTransitionLayout,
                                animatedVisibilityScope = this@AnimatedVisibility,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MainShellContent(
    container: CineVerseContainer,
    selectedSection: AppSection,
    onSectionSelected: (AppSection) -> Unit,
    savedMovies: List<com.kmp.cineverse.presentation.state.MovieUiModel>,
    savedMoviesStore: SavedMoviesStore,
    showMovieSearch: Boolean,
    onShowMovieSearchChange: (Boolean) -> Unit,
    showSaved: Boolean,
    onShowSavedChange: (Boolean) -> Unit,
    onJobsFiltersVisibilityChange: (Boolean) -> Unit,
    onDetailOpen: (DetailOverlay) -> Unit,
    sharedTransitionScope: androidx.compose.animation.SharedTransitionScope,
    animatedVisibilityScope: androidx.compose.animation.AnimatedVisibilityScope?,
) {
    val productsViewModel = viewModel { ProductsViewModel(container.getProductsUseCase) }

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
                    onMovieClick = { onDetailOpen(DetailOverlay.Movie(it)) },
                    onCategorySelected = viewModel::selectCategory,
                    onLoadMore = viewModel::loadNextPage,
                    onRetry = viewModel::retry,
                    sharedTransitionScope = sharedTransitionScope,
                    animatedVisibilityScope = animatedVisibilityScope,
                )
            }

            AppSection.Products -> {
                val uiState by productsViewModel.uiState.collectAsState()
                ProductsScreen(
                    uiState = uiState,
                    onProductClick = { onDetailOpen(DetailOverlay.Product(id = it.id, preview = it)) },
                    onCategorySelected = productsViewModel::selectCategory,
                    onRetry = productsViewModel::retry,
                )
            }

            AppSection.Jobs -> {
                val viewModel = viewModel { JobsViewModel(container.getJobsUseCase) }
                val uiState by viewModel.uiState.collectAsState()
                JobsScreen(
                    uiState = uiState,
                    onQueryChange = viewModel::onQueryChange,
                    onLocationChange = viewModel::onLocationChange,
                    onExperienceChange = viewModel::onExperienceChange,
                    onRemoteToggle = viewModel::onRemoteToggle,
                    onSortChange = viewModel::onSortChange,
                    onSalaryRangeChange = viewModel::onSalaryRangeChange,
                    onScheduleToggle = viewModel::onScheduleToggle,
                    onEmploymentTypeToggle = viewModel::onEmploymentTypeToggle,
                    onBookmarkToggle = viewModel::onBookmarkToggle,
                    onMobileFiltersToggle = viewModel::onMobileFiltersToggle,
                    onMobileFiltersVisibilityChange = onJobsFiltersVisibilityChange,
                    onJobClick = { onDetailOpen(DetailOverlay.Job(it)) },
                    onRetry = viewModel::retry,
                )
            }

            AppSection.Users -> {
                val viewModel = viewModel { UsersViewModel(container.getUsersUseCase) }
                val uiState by viewModel.uiState.collectAsState()
                UsersScreen(
                    uiState = uiState,
                    onUserClick = { onDetailOpen(DetailOverlay.User(it)) },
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
                    onPhotoClick = { onDetailOpen(DetailOverlay.Photo(it)) },
                    onRetry = viewModel::retry,
                )
            }

            AppSection.Blogs -> {
                val viewModel = viewModel { BlogsViewModel(container.getBlogsUseCase) }
                val uiState by viewModel.uiState.collectAsState()
                BlogsScreen(
                    uiState = uiState,
                    onBlogClick = { onDetailOpen(DetailOverlay.Blog(it)) },
                    onRetry = viewModel::retry,
                )
            }

            AppSection.Explore -> {
                ExploreScreen(
                    onSectionSelected = onSectionSelected,
                    onMovieSearchClick = { onShowMovieSearchChange(true) },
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
                    onCategorySelected = viewModel::onCategorySelected,
                    onMovieClick = { onDetailOpen(DetailOverlay.Movie(it)) },
                    onProductClick = { onDetailOpen(DetailOverlay.Product(it)) },
                    onJobClick = { onDetailOpen(DetailOverlay.Job(it)) },
                    onPhotoClick = { onDetailOpen(DetailOverlay.Photo(it)) },
                    onBlogClick = { onDetailOpen(DetailOverlay.Blog(it)) },
                    savedCount = savedMovies.size,
                    onSavedClick = { onShowSavedChange(true) },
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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(BackgroundDark),
            ) {
                com.kmp.cineverse.presentation.components.BackHeader(
                    title = "Discover Movies",
                    onBack = { onShowMovieSearchChange(false) },
                )
                SearchScreen(
                    uiState = uiState,
                    onQueryChange = viewModel::onQueryChange,
                    onMovieClick = {
                        onShowMovieSearchChange(false)
                        onDetailOpen(DetailOverlay.Movie(it))
                    },
                    isTabMode = true,
                )
            }
        }

        if (showSaved) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(BackgroundDark),
            ) {
                com.kmp.cineverse.presentation.components.BackHeader(
                    title = "Saved",
                    onBack = { onShowSavedChange(false) },
                )
                SavedScreen(
                    savedMovies = savedMovies,
                    onMovieClick = { onDetailOpen(DetailOverlay.Movie(it)) },
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}

@Composable
private fun DetailOverlayContent(
    overlay: DetailOverlay,
    container: CineVerseContainer,
    savedMoviesStore: SavedMoviesStore,
    onBack: () -> Unit,
    onDetailOpen: (DetailOverlay) -> Unit,
    sharedTransitionScope: androidx.compose.animation.SharedTransitionScope,
    animatedVisibilityScope: androidx.compose.animation.AnimatedVisibilityScope?,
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
                sharedTransitionScope = sharedTransitionScope,
                animatedVisibilityScope = animatedVisibilityScope,
                modifier = Modifier.fillMaxSize(),
            )
        }

        is DetailOverlay.User -> {
            val viewModel = viewModel(key = overlay.id) {
                UserDetailsViewModel(overlay.id, container.getUserDetailsUseCase)
            }
            val uiState by viewModel.uiState.collectAsState()
            UserDetailsScreen(uiState, onBack = onBack, onRetry = viewModel::retry, modifier = Modifier.fillMaxSize())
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
                PhotoViewerViewModel(overlay.id, container.getPhotoDetailsUseCase)
            }
            val uiState by viewModel.uiState.collectAsState()
            PhotoViewerScreen(uiState, onBack = onBack, onRetry = viewModel::retry, modifier = Modifier.fillMaxSize())
        }

        is DetailOverlay.Job -> {
            val viewModel = viewModel(key = overlay.id) {
                JobDetailsViewModel(overlay.id, container.getJobDetailsUseCase)
            }
            val uiState by viewModel.uiState.collectAsState()
            JobDetailsScreen(uiState, onBack = onBack, onRetry = viewModel::retry, modifier = Modifier.fillMaxSize())
        }

        is DetailOverlay.Blog -> {
            val viewModel = viewModel(key = overlay.id) {
                BlogDetailsViewModel(overlay.id, container.getBlogDetailsUseCase)
            }
            val uiState by viewModel.uiState.collectAsState()
            BlogDetailsScreen(uiState, onBack = onBack, onRetry = viewModel::retry, modifier = Modifier.fillMaxSize())
        }
    }
}
