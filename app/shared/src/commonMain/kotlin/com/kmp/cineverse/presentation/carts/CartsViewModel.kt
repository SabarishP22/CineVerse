package com.kmp.cineverse.presentation.carts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kmp.cineverse.core.common.AppResult
import com.kmp.cineverse.domain.usecase.GetCartsUseCase
import com.kmp.cineverse.presentation.state.CartUiModel
import com.kmp.cineverse.presentation.state.ContentListUiState
import com.kmp.cineverse.presentation.state.toUiModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CartsViewModel(private val getCartsUseCase: GetCartsUseCase) : ViewModel() {
    private val _uiState = MutableStateFlow<ContentListUiState<CartUiModel>>(ContentListUiState.Loading)
    val uiState: StateFlow<ContentListUiState<CartUiModel>> = _uiState.asStateFlow()

    init { load() }

    fun load() = viewModelScope.launch {
        val hasCached = when (val state = _uiState.value) {
            is ContentListUiState.Success -> state.items.isNotEmpty()
            else -> false
        }
        if (!hasCached) {
            _uiState.value = ContentListUiState.Loading
        }
        when (val result = getCartsUseCase()) {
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
