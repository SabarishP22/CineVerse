package com.kmp.cineverse.presentation.navigation

import androidx.compose.foundation.layout.Box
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
import com.kmp.cineverse.isWideLayoutPlatform
import com.kmp.cineverse.presentation.blogs.BlogsScreen
import com.kmp.cineverse.presentation.blogs.BlogsViewModel
import com.kmp.cineverse.presentation.carts.CartsScreen
import com.kmp.cineverse.presentation.carts.CartsViewModel
import com.kmp.cineverse.presentation.components.AppNavigationShell
import com.kmp.cineverse.presentation.explore.ExploreScreen
import com.kmp.cineverse.presentation.home.HomeScreen
import com.kmp.cineverse.presentation.home.HomeViewModel
import com.kmp.cineverse.presentation.jobs.JobsScreen
import com.kmp.cineverse.presentation.jobs.JobsViewModel
import com.kmp.cineverse.presentation.photos.PhotosScreen
import com.kmp.cineverse.presentation.photos.PhotosViewModel
import com.kmp.cineverse.presentation.products.ProductsScreen
import com.kmp.cineverse.presentation.products.ProductsViewModel
import com.kmp.cineverse.presentation.saved.SavedMoviesStore
import com.kmp.cineverse.presentation.search.GlobalSearchScreen
import com.kmp.cineverse.presentation.search.GlobalSearchViewModel
import com.kmp.cineverse.presentation.todos.TodosScreen
import com.kmp.cineverse.presentation.todos.TodosViewModel
import com.kmp.cineverse.presentation.users.UsersScreen
import com.kmp.cineverse.presentation.users.UsersViewModel
import com.kmp.cineverse.presentation.state.ContentListUiState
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
    var photoScrollToId by remember { mutableStateOf<String?>(null) }
    var activePhotoViewerId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(detailOverlay) {
        activePhotoViewerId = when (val overlay = detailOverlay) {
            is DetailOverlay.Photo -> overlay.id
            else -> null
        }
    }

    val savedMovies by savedMoviesStore.savedMovies.collectAsState()

    LaunchedEffect(selectedSection) {
        if (selectedSection != AppSection.Jobs) {
            showJobsFilters = false
        }
    }

    val openDetailOverlay: (DetailOverlay) -> Unit = { detailOverlay = it }
    val closeDetailOverlay: () -> Unit = { detailOverlay = null }

    val handleBack: () -> Unit = {
        val photoOverlay = detailOverlay as? DetailOverlay.Photo
        if (photoOverlay != null) {
            photoScrollToId = activePhotoViewerId ?: photoOverlay.id
            closeDetailOverlay()
        } else {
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
                showMovieSearch = showMovieSearch,
                onShowMovieSearchChange = { showMovieSearch = it },
                showSaved = showSaved,
                onShowSavedChange = { showSaved = it },
                onJobsFiltersVisibilityChange = { showJobsFilters = it },
                onDetailOpen = openDetailOverlay,
                photoScrollToId = photoScrollToId,
                onPhotoScrollConsumed = { photoScrollToId = null },
            )

            AnimatedDetailOverlay(
                overlay = detailOverlay,
                container = container,
                savedMoviesStore = savedMoviesStore,
                onBack = closeDetailOverlay,
                onPhotoBack = { photoId ->
                    photoScrollToId = photoId
                    closeDetailOverlay()
                },
                onPhotoPageChange = { activePhotoViewerId = it },
                onDetailOpen = openDetailOverlay,
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(2f),
            )
        }
    }
}

@Composable
private fun MainShellContent(
    container: CineVerseContainer,
    selectedSection: AppSection,
    onSectionSelected: (AppSection) -> Unit,
    savedMovies: List<com.kmp.cineverse.presentation.state.MovieUiModel>,
    showMovieSearch: Boolean,
    onShowMovieSearchChange: (Boolean) -> Unit,
    showSaved: Boolean,
    onShowSavedChange: (Boolean) -> Unit,
    onJobsFiltersVisibilityChange: (Boolean) -> Unit,
    onDetailOpen: (DetailOverlay) -> Unit,
    photoScrollToId: String?,
    onPhotoScrollConsumed: () -> Unit,
    modifier: Modifier = Modifier,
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

    Box(modifier = modifier.fillMaxSize()) {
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
                    onPhotoClick = { photoId ->
                        val gallery = (uiState as? ContentListUiState.Success)?.items.orEmpty()
                        onDetailOpen(DetailOverlay.Photo(id = photoId, gallery = gallery))
                    },
                    onRetry = photosViewModel::retry,
                    scrollToPhotoId = photoScrollToId,
                    onScrollToPhotoConsumed = onPhotoScrollConsumed,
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

        MovieSearchOverlay(
            visible = showMovieSearch,
            container = container,
            onBack = { onShowMovieSearchChange(false) },
            onMovieClick = {
                onShowMovieSearchChange(false)
                onDetailOpen(DetailOverlay.Movie(it))
            },
        )

        SavedMoviesOverlay(
            visible = showSaved,
            savedMovies = savedMovies,
            onBack = { onShowSavedChange(false) },
            onMovieClick = { onDetailOpen(DetailOverlay.Movie(it)) },
        )
    }
}
