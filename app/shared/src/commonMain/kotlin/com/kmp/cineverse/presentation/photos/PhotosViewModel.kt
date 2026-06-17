package com.kmp.cineverse.presentation.photos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kmp.cineverse.core.common.AppResult
import com.kmp.cineverse.domain.usecase.GetPhotoDetailsUseCase
import com.kmp.cineverse.domain.usecase.GetPhotosUseCase
import com.kmp.cineverse.presentation.state.ContentDetailUiState
import com.kmp.cineverse.presentation.state.ContentListUiState
import com.kmp.cineverse.presentation.state.PhotoUiModel
import com.kmp.cineverse.presentation.state.toUiModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PhotosViewModel(private val getPhotosUseCase: GetPhotosUseCase) : ViewModel() {
    private val _uiState = MutableStateFlow<ContentListUiState<PhotoUiModel>>(ContentListUiState.Loading)
    val uiState: StateFlow<ContentListUiState<PhotoUiModel>> = _uiState.asStateFlow()

    init { load() }

    fun load() = viewModelScope.launch {
        val hasCached = when (val state = _uiState.value) {
            is ContentListUiState.Success -> state.items.isNotEmpty()
            else -> false
        }
        if (!hasCached) {
            _uiState.value = ContentListUiState.Loading
        }
        when (val result = getPhotosUseCase()) {
            is AppResult.Success -> _uiState.value = ContentListUiState.Success(result.data.map { it.toUiModel() })
            is AppResult.Error -> {
                if (!hasCached) {
                    _uiState.value = ContentListUiState.Error(result.message)
                }
            }
            AppResult.Empty -> _uiState.value = ContentListUiState.Success(emptyList())
            AppResult.Loading -> Unit
        }
    }

    fun retry() = load()
}

class PhotoViewerViewModel(
    private val photoId: String,
    private val getPhotoDetailsUseCase: GetPhotoDetailsUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow<ContentDetailUiState<PhotoUiModel>>(ContentDetailUiState.Loading)
    val uiState: StateFlow<ContentDetailUiState<PhotoUiModel>> = _uiState.asStateFlow()

    init { load() }

    fun load() = viewModelScope.launch {
        _uiState.value = ContentDetailUiState.Loading
        when (val result = getPhotoDetailsUseCase(photoId)) {
            is AppResult.Success -> _uiState.value = ContentDetailUiState.Success(result.data.toUiModel())
            is AppResult.Error -> _uiState.value = ContentDetailUiState.Error(result.message)
            AppResult.Empty, AppResult.Loading -> _uiState.value = ContentDetailUiState.Error("Photo not found")
        }
    }

    fun retry() = load()
}
