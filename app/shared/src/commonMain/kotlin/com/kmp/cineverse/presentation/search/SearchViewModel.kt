package com.kmp.cineverse.presentation.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kmp.cineverse.domain.usecase.SearchMoviesUseCase
import com.kmp.cineverse.domain.usecase.WarmSearchCacheUseCase
import com.kmp.cineverse.presentation.state.SearchUiState
import com.kmp.cineverse.presentation.state.toUiModels
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class)
class SearchViewModel(
    private val searchMoviesUseCase: SearchMoviesUseCase,
    private val warmSearchCacheUseCase: WarmSearchCacheUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow<SearchUiState>(SearchUiState.Idle)
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private val queryFlow = MutableStateFlow("")
    private var cacheWarmed = false

    init {
        queryFlow
            .debounce(300)
            .distinctUntilChanged()
            .onEach { query -> handleQuery(query) }
            .launchIn(viewModelScope)
    }

    fun onQueryChange(query: String) {
        queryFlow.value = query
    }

    private suspend fun handleQuery(query: String) {
        if (query.isBlank()) {
            _uiState.value = SearchUiState.Idle
            return
        }

        if (!cacheWarmed) {
            cacheWarmed = true
            warmSearchCacheUseCase(maxPages = 5)
        }

        publishResults(query)
    }

    private fun publishResults(query: String) {
        val results = searchMoviesUseCase(query)
        _uiState.value = if (results.isEmpty()) {
            SearchUiState.Empty
        } else {
            SearchUiState.Results(
                movies = results.distinctBy { it.id }.toUiModels(),
                query = query,
            )
        }
    }
}
