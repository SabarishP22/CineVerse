package com.kmp.cineverse.presentation.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kmp.cineverse.domain.usecase.GlobalSearchResults
import com.kmp.cineverse.domain.usecase.GlobalSearchUseCase
import com.kmp.cineverse.domain.usecase.SearchResultCategory
import com.kmp.cineverse.domain.usecase.WarmGlobalSearchCacheUseCase
import com.kmp.cineverse.presentation.state.BlogUiModel
import com.kmp.cineverse.presentation.state.JobUiModel
import com.kmp.cineverse.presentation.state.MovieUiModel
import com.kmp.cineverse.presentation.state.PhotoUiModel
import com.kmp.cineverse.presentation.state.ProductUiModel
import com.kmp.cineverse.presentation.state.toUiModel
import com.kmp.cineverse.presentation.state.toUiModels
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GlobalSearchUiState(
    val query: String = "",
    val selectedCategory: SearchResultCategory = SearchResultCategory.All,
    val isSearching: Boolean = false,
    val isWarming: Boolean = false,
    val movies: List<MovieUiModel> = emptyList(),
    val products: List<ProductUiModel> = emptyList(),
    val jobs: List<JobUiModel> = emptyList(),
    val photos: List<PhotoUiModel> = emptyList(),
    val blogs: List<BlogUiModel> = emptyList(),
    val hasSearched: Boolean = false,
) {
    val availableCategories: List<SearchResultCategory>
        get() = SearchResultCategory.entries.filter { category ->
            category == SearchResultCategory.All || countFor(category) > 0
        }

    fun countFor(category: SearchResultCategory): Int = when (category) {
        SearchResultCategory.All -> movies.size + products.size + jobs.size + photos.size + blogs.size
        SearchResultCategory.Movies -> movies.size
        SearchResultCategory.Products -> products.size
        SearchResultCategory.Jobs -> jobs.size
        SearchResultCategory.Photos -> photos.size
        SearchResultCategory.Blogs -> blogs.size
    }

    val isEmpty: Boolean
        get() = hasSearched && countFor(SearchResultCategory.All) == 0

    val showMovies: Boolean
        get() = movies.isNotEmpty() && (selectedCategory == SearchResultCategory.All || selectedCategory == SearchResultCategory.Movies)

    val showProducts: Boolean
        get() = products.isNotEmpty() && (selectedCategory == SearchResultCategory.All || selectedCategory == SearchResultCategory.Products)

    val showJobs: Boolean
        get() = jobs.isNotEmpty() && (selectedCategory == SearchResultCategory.All || selectedCategory == SearchResultCategory.Jobs)

    val showPhotos: Boolean
        get() = photos.isNotEmpty() && (selectedCategory == SearchResultCategory.All || selectedCategory == SearchResultCategory.Photos)

    val showBlogs: Boolean
        get() = blogs.isNotEmpty() && (selectedCategory == SearchResultCategory.All || selectedCategory == SearchResultCategory.Blogs)
}

@OptIn(FlowPreview::class)
class GlobalSearchViewModel(
    private val globalSearchUseCase: GlobalSearchUseCase,
    private val warmGlobalSearchCacheUseCase: WarmGlobalSearchCacheUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(GlobalSearchUiState())
    val uiState: StateFlow<GlobalSearchUiState> = _uiState.asStateFlow()
    private val queryFlow = MutableStateFlow("")
    private var cacheWarmed = false

    init {
        queryFlow
            .debounce(300)
            .distinctUntilChanged()
            .onEach { query -> performSearch(query) }
            .launchIn(viewModelScope)
    }

    fun onQueryChange(query: String) {
        _uiState.update { it.copy(query = query) }
        queryFlow.value = query
    }

    fun onCategorySelected(category: SearchResultCategory) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    private suspend fun performSearch(query: String) {
        if (query.isBlank()) {
            _uiState.update {
                it.copy(
                    isSearching = false,
                    isWarming = false,
                    hasSearched = false,
                    selectedCategory = SearchResultCategory.All,
                    movies = emptyList(),
                    products = emptyList(),
                    jobs = emptyList(),
                    photos = emptyList(),
                    blogs = emptyList(),
                )
            }
            return
        }
        if (!cacheWarmed) {
            _uiState.update { it.copy(isWarming = true) }
            warmGlobalSearchCacheUseCase()
            cacheWarmed = true
            _uiState.update { it.copy(isWarming = false) }
        }
        _uiState.update { it.copy(isSearching = true) }
        val results: GlobalSearchResults = globalSearchUseCase(query)
        _uiState.update {
            it.copy(
                isSearching = false,
                hasSearched = true,
                selectedCategory = SearchResultCategory.All,
                movies = results.movies.toUiModels(),
                products = results.products.map { p -> p.toUiModel() },
                jobs = results.jobs.map { j -> j.toUiModel() },
                photos = results.photos.map { p -> p.toUiModel() },
                blogs = results.blogs.map { b -> b.toUiModel() },
            )
        }
    }
}
