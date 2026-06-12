package com.kmp.cineverse.presentation.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kmp.cineverse.core.common.AppResult
import com.kmp.cineverse.domain.usecase.GetMovieDetailsUseCase
import com.kmp.cineverse.domain.usecase.GetSimilarMoviesUseCase
import com.kmp.cineverse.presentation.state.DetailsUiState
import com.kmp.cineverse.presentation.state.toUiModels
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DetailsViewModel(
    private val movieId: String,
    private val getMovieDetailsUseCase: GetMovieDetailsUseCase,
    private val getSimilarMoviesUseCase: GetSimilarMoviesUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow<DetailsUiState>(DetailsUiState.Loading)
    val uiState: StateFlow<DetailsUiState> = _uiState.asStateFlow()

    init {
        loadDetails()
    }

    fun loadDetails() {
        viewModelScope.launch {
            _uiState.value = DetailsUiState.Loading
            when (val result = getMovieDetailsUseCase(movieId)) {
                is AppResult.Success -> {
                    val similar = getSimilarMoviesUseCase(result.data)
                    _uiState.value = DetailsUiState.Success(
                        movie = result.data,
                        similarMovies = similar.distinctBy { it.id }.toUiModels(),
                    )
                }

                is AppResult.Error -> {
                    _uiState.value = DetailsUiState.Error(result.message)
                }

                AppResult.Empty -> {
                    _uiState.value = DetailsUiState.Error("Movie not found")
                }

                AppResult.Loading -> Unit
            }
        }
    }

    fun retry() = loadDetails()
}
