package com.kmp.cineverse.presentation.products

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kmp.cineverse.core.common.AppResult
import com.kmp.cineverse.domain.usecase.GetProductDetailsUseCase
import com.kmp.cineverse.domain.usecase.GetProductsUseCase
import com.kmp.cineverse.presentation.state.ContentDetailUiState
import com.kmp.cineverse.presentation.state.ContentListUiState
import com.kmp.cineverse.presentation.state.ProductUiModel
import com.kmp.cineverse.presentation.state.toUiModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProductsViewModel(private val getProductsUseCase: GetProductsUseCase) : ViewModel() {
    private val _uiState = MutableStateFlow<ContentListUiState<ProductUiModel>>(ContentListUiState.Loading)
    val uiState: StateFlow<ContentListUiState<ProductUiModel>> = _uiState.asStateFlow()

    init { load() }

    fun load() = viewModelScope.launch {
        _uiState.value = ContentListUiState.Loading
        when (val result = getProductsUseCase()) {
            is AppResult.Success -> _uiState.value = ContentListUiState.Success(result.data.map { it.toUiModel() })
            is AppResult.Error -> _uiState.value = ContentListUiState.Error(result.message)
            AppResult.Empty -> _uiState.value = ContentListUiState.Success(emptyList())
            AppResult.Loading -> Unit
        }
    }

    fun retry() = load()
}

class ProductDetailsViewModel(
    private val productId: String,
    private val getProductDetailsUseCase: GetProductDetailsUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow<ContentDetailUiState<ProductUiModel>>(ContentDetailUiState.Loading)
    val uiState: StateFlow<ContentDetailUiState<ProductUiModel>> = _uiState.asStateFlow()

    init { load() }

    fun load() = viewModelScope.launch {
        _uiState.value = ContentDetailUiState.Loading
        when (val result = getProductDetailsUseCase(productId)) {
            is AppResult.Success -> _uiState.value = ContentDetailUiState.Success(result.data.toUiModel())
            is AppResult.Error -> _uiState.value = ContentDetailUiState.Error(result.message)
            AppResult.Empty, AppResult.Loading -> _uiState.value = ContentDetailUiState.Error("Product not found")
        }
    }

    fun retry() = load()
}
