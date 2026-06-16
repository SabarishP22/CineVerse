package com.kmp.cineverse.presentation.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kmp.cineverse.domain.usecase.GlobalSearchResults
import com.kmp.cineverse.domain.usecase.GlobalSearchUseCase
import com.kmp.cineverse.domain.usecase.WarmGlobalSearchCacheUseCase
import com.kmp.cineverse.presentation.state.BlogUiModel
import com.kmp.cineverse.presentation.state.GameUiModel
import com.kmp.cineverse.presentation.state.JobUiModel
import com.kmp.cineverse.presentation.state.MovieUiModel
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
    val isSearching: Boolean = false,
    val isWarming: Boolean = true,
    val movies: List<MovieUiModel> = emptyList(),
    val products: List<ProductUiModel> = emptyList(),
    val jobs: List<JobUiModel> = emptyList(),
    val games: List<GameUiModel> = emptyList(),
    val blogs: List<BlogUiModel> = emptyList(),
    val hasSearched: Boolean = false,
) {
    val isEmpty: Boolean
        get() = hasSearched && movies.isEmpty() && products.isEmpty() &&
            jobs.isEmpty() && games.isEmpty() && blogs.isEmpty()
}

@OptIn(FlowPreview::class)
class GlobalSearchViewModel(
    private val globalSearchUseCase: GlobalSearchUseCase,
    private val warmGlobalSearchCacheUseCase: WarmGlobalSearchCacheUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(GlobalSearchUiState())
    val uiState: StateFlow<GlobalSearchUiState> = _uiState.asStateFlow()
    private val queryFlow = MutableStateFlow("")

    init {
        viewModelScope.launch {
            warmGlobalSearchCacheUseCase()
            _uiState.update { it.copy(isWarming = false) }
        }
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

    private suspend fun performSearch(query: String) {
        if (query.isBlank()) {
            _uiState.update {
                it.copy(isSearching = false, hasSearched = false, movies = emptyList(),
                    products = emptyList(), jobs = emptyList(), games = emptyList(), blogs = emptyList())
            }
            return
        }
        _uiState.update { it.copy(isSearching = true) }
        val results: GlobalSearchResults = globalSearchUseCase(query)
        _uiState.update {
            it.copy(
                isSearching = false,
                hasSearched = true,
                movies = results.movies.toUiModels(),
                products = results.products.map { p -> p.toUiModel() },
                jobs = results.jobs.map { j -> j.toUiModel() },
                games = results.games.map { g -> g.toUiModel() },
                blogs = results.blogs.map { b -> b.toUiModel() },
            )
        }
    }
}
