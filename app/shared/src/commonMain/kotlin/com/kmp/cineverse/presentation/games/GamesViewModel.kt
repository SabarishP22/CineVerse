package com.kmp.cineverse.presentation.games

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kmp.cineverse.core.common.AppResult
import com.kmp.cineverse.domain.usecase.GetGameDetailsUseCase
import com.kmp.cineverse.domain.usecase.GetGamesUseCase
import com.kmp.cineverse.presentation.state.ContentDetailUiState
import com.kmp.cineverse.presentation.state.GameUiModel
import com.kmp.cineverse.presentation.state.toUiModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GamesUiState(
    val games: List<GameUiModel> = emptyList(),
    val isLoading: Boolean = true,
    val isLoadingMore: Boolean = false,
    val error: String? = null,
    val hasMore: Boolean = true,
)

class GamesViewModel(private val getGamesUseCase: GetGamesUseCase) : ViewModel() {
    private val _uiState = MutableStateFlow(GamesUiState())
    val uiState: StateFlow<GamesUiState> = _uiState.asStateFlow()
    private var nextCursor: String? = null

    init { loadInitial() }

    fun loadInitial() = viewModelScope.launch {
        _uiState.update { GamesUiState(isLoading = true) }
        nextCursor = null
        when (val result = getGamesUseCase(null)) {
            is AppResult.Success -> {
                nextCursor = result.data.nextCursor
                _uiState.update {
                    GamesUiState(
                        games = result.data.games.map { it.toUiModel() },
                        isLoading = false,
                        hasMore = result.data.hasMore,
                    )
                }
            }
            is AppResult.Error -> _uiState.update { GamesUiState(isLoading = false, error = result.message) }
            AppResult.Empty -> _uiState.update { GamesUiState(isLoading = false, hasMore = false) }
            AppResult.Loading -> Unit
        }
    }

    fun loadMore() {
        val state = _uiState.value
        if (state.isLoadingMore || !state.hasMore || nextCursor == null) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMore = true) }
            when (val result = getGamesUseCase(nextCursor)) {
                is AppResult.Success -> {
                    nextCursor = result.data.nextCursor
                    _uiState.update {
                        it.copy(
                            games = it.games + result.data.games.map { g -> g.toUiModel() },
                            isLoadingMore = false,
                            hasMore = result.data.hasMore,
                        )
                    }
                }
                is AppResult.Error -> _uiState.update { it.copy(isLoadingMore = false, error = result.message) }
                AppResult.Empty -> _uiState.update { it.copy(isLoadingMore = false, hasMore = false) }
                AppResult.Loading -> Unit
            }
        }
    }

    fun retry() = loadInitial()
}

class GameDetailsViewModel(
    private val gameId: String,
    private val getGameDetailsUseCase: GetGameDetailsUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow<ContentDetailUiState<com.kmp.cineverse.domain.games.Game>>(ContentDetailUiState.Loading)
    val uiState: StateFlow<ContentDetailUiState<com.kmp.cineverse.domain.games.Game>> = _uiState.asStateFlow()

    init { load() }

    fun load() = viewModelScope.launch {
        _uiState.value = ContentDetailUiState.Loading
        when (val result = getGameDetailsUseCase(gameId)) {
            is AppResult.Success -> _uiState.value = ContentDetailUiState.Success(result.data)
            is AppResult.Error -> _uiState.value = ContentDetailUiState.Error(result.message)
            AppResult.Empty, AppResult.Loading -> _uiState.value = ContentDetailUiState.Error("Game not found")
        }
    }

    fun retry() = load()
}
