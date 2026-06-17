package com.kmp.cineverse.presentation.photos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kmp.cineverse.core.common.AppResult
import com.kmp.cineverse.domain.usecase.GetPhotoDetailsUseCase
import com.kmp.cineverse.domain.usecase.GetPhotosUseCase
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

sealed class PhotoGalleryUiState {
    data object Loading : PhotoGalleryUiState()

    data class Ready(
        val photos: List<PhotoUiModel>,
        val initialIndex: Int,
    ) : PhotoGalleryUiState()

    data class Error(val message: String) : PhotoGalleryUiState()
}

class PhotoViewerViewModel(
    private val initialPhotoId: String,
    private val gallery: List<PhotoUiModel>,
    private val getPhotoDetailsUseCase: GetPhotoDetailsUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow<PhotoGalleryUiState>(PhotoGalleryUiState.Loading)
    val uiState: StateFlow<PhotoGalleryUiState> = _uiState.asStateFlow()

    init {
        if (gallery.isNotEmpty()) {
            val initialIndex = gallery.indexOfFirst { it.id == initialPhotoId }.coerceAtLeast(0)
            _uiState.value = PhotoGalleryUiState.Ready(gallery, initialIndex)
        } else {
            loadSingle()
        }
    }

    private fun loadSingle() = viewModelScope.launch {
        _uiState.value = PhotoGalleryUiState.Loading
        when (val result = getPhotoDetailsUseCase(initialPhotoId)) {
            is AppResult.Success -> {
                val photo = result.data.toUiModel()
                _uiState.value = PhotoGalleryUiState.Ready(listOf(photo), 0)
            }
            is AppResult.Error -> _uiState.value = PhotoGalleryUiState.Error(result.message)
            AppResult.Empty, AppResult.Loading -> {
                _uiState.value = PhotoGalleryUiState.Error("Photo not found")
            }
        }
    }

    fun retry() {
        if (gallery.isNotEmpty()) {
            val initialIndex = gallery.indexOfFirst { it.id == initialPhotoId }.coerceAtLeast(0)
            _uiState.value = PhotoGalleryUiState.Ready(gallery, initialIndex)
        } else {
            loadSingle()
        }
    }
}
