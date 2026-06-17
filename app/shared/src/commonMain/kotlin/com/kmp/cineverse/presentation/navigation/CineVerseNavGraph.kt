package com.kmp.cineverse.presentation.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.kmp.cineverse.presentation.platform.PlatformBackHandler

@Composable
fun CineVerseNavGraph(
    container: CineVerseContainer,
    savedMoviesStore: SavedMoviesStore,
    onExitApp: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var selectedSection by rememberSaveable { mutableStateOf(AppSection.Movies) }
    var detailOverlay by remember { mutableStateOf<DetailOverlay?>(null) }
    var showSaved by rememberSaveable { mutableStateOf(false) }
    var showMovieSearch by rememberSaveable { mutableStateOf(false) }
    var showJobsFilters by remember { mutableStateOf(false) }

    val savedMovies by savedMoviesStore.savedMovies.collectAsState()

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

    AppNavigationShell(
        selectedSection = selectedSection,
        onSectionSelected = { selectedSection = it },
        showBottomBar = detailOverlay == null && !showSaved && !showMovieSearch && !showJobsFilters,
        modifier = modifier,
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
            )

            val currentOverlay = detailOverlay
            if (currentOverlay != null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .zIndex(1f),
                ) {
                    DetailOverlayContent(
                        overlay = currentOverlay,
                        container = container,
                        savedMoviesStore = savedMoviesStore,
                        onBack = closeDetailOverlay,
                        onDetailOpen = openDetailOverlay,
                    )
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
) {
    val homeViewModel = viewModel {
        HomeViewModel(
            getMoviesUseCase = container.getMoviesUseCase,
            genreFilterUseCase = container.genreFilterUseCase,
        )
    }
    val productsViewModel = viewModel { ProductsViewModel(container.getProductsUseCase) }
    val jobsViewModel = viewModel { JobsViewModel(container.getJobsUseCase) }
    val usersViewModel = viewModel { UsersViewModel(container.getUsersUseCase) }
    val todosViewModel = viewModel { TodosViewModel(container.getTodosUseCase) }
    val cartsViewModel = viewModel { CartsViewModel(container.getCartsUseCase) }
    val photosViewModel = viewModel { PhotosViewModel(container.getPhotosUseCase) }
    val blogsViewModel = viewModel { BlogsViewModel(container.getBlogsUseCase) }
    val globalSearchViewModel = viewModel {
        GlobalSearchViewModel(
            globalSearchUseCase = container.globalSearchUseCase,
            warmGlobalSearchCacheUseCase = container.warmGlobalSearchCacheUseCase,
        )
    }

    LaunchedEffect(Unit) {
        container.prefetchAppDataUseCase()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (selectedSection) {
            AppSection.Movies -> {
                val uiState by homeViewModel.uiState.collectAsState()
                HomeScreen(
                    uiState = uiState,
                    onMovieClick = { onDetailOpen(DetailOverlay.Movie(it)) },
                    onCategorySelected = homeViewModel::selectCategory,
                    onLoadMore = homeViewModel::loadNextPage,
                    onRetry = homeViewModel::retry,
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
                val uiState by jobsViewModel.uiState.collectAsState()
                JobsScreen(
                    uiState = uiState,
                    onQueryChange = jobsViewModel::onQueryChange,
                    onLocationChange = jobsViewModel::onLocationChange,
                    onExperienceChange = jobsViewModel::onExperienceChange,
                    onRemoteToggle = jobsViewModel::onRemoteToggle,
                    onSortChange = jobsViewModel::onSortChange,
                    onSalaryRangeChange = jobsViewModel::onSalaryRangeChange,
                    onScheduleToggle = jobsViewModel::onScheduleToggle,
                    onEmploymentTypeToggle = jobsViewModel::onEmploymentTypeToggle,
                    onBookmarkToggle = jobsViewModel::onBookmarkToggle,
                    onMobileFiltersToggle = jobsViewModel::onMobileFiltersToggle,
                    onMobileFiltersVisibilityChange = onJobsFiltersVisibilityChange,
                    onJobClick = { onDetailOpen(DetailOverlay.Job(it)) },
                    onRetry = jobsViewModel::retry,
                )
            }

            AppSection.Users -> {
                val uiState by usersViewModel.uiState.collectAsState()
                UsersScreen(
                    uiState = uiState,
                    onUserClick = { onDetailOpen(DetailOverlay.User(it)) },
                    onRetry = usersViewModel::retry,
                )
            }

            AppSection.Todos -> {
                val uiState by todosViewModel.uiState.collectAsState()
                TodosScreen(
                    uiState = uiState,
                    onQueryChange = todosViewModel::onQueryChange,
                    onFilterChange = todosViewModel::onFilterChange,
                    onRetry = todosViewModel::retry,
                )
            }

            AppSection.Carts -> {
                val uiState by cartsViewModel.uiState.collectAsState()
                CartsScreen(uiState = uiState, onRetry = cartsViewModel::retry)
            }

            AppSection.Photos -> {
                val uiState by photosViewModel.uiState.collectAsState()
                PhotosScreen(
                    uiState = uiState,
                    onPhotoClick = { onDetailOpen(DetailOverlay.Photo(it)) },
                    onRetry = photosViewModel::retry,
                )
            }

            AppSection.Blogs -> {
                val uiState by blogsViewModel.uiState.collectAsState()
                BlogsScreen(
                    uiState = uiState,
                    onBlogClick = { onDetailOpen(DetailOverlay.Blog(it)) },
                    onRetry = blogsViewModel::retry,
                )
            }

            AppSection.Explore -> {
                ExploreScreen(
                    onSectionSelected = onSectionSelected,
                    onMovieSearchClick = { onShowMovieSearchChange(true) },
                )
            }

            AppSection.GlobalSearch -> {
                val uiState by globalSearchViewModel.uiState.collectAsState()
                GlobalSearchScreen(
                    uiState = uiState,
                    onQueryChange = globalSearchViewModel::onQueryChange,
                    onCategorySelected = globalSearchViewModel::onCategorySelected,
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
                    showTitle = false,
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
