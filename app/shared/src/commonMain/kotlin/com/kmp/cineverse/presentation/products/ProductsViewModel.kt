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

data class ProductsUiState(
    val listState: ContentListUiState<ProductUiModel> = ContentListUiState.Loading,
    val allItems: List<ProductUiModel> = emptyList(),
    val filteredItems: List<ProductUiModel> = emptyList(),
    val categories: List<String> = emptyList(),
    val selectedCategory: String? = null,
)

class ProductsViewModel(private val getProductsUseCase: GetProductsUseCase) : ViewModel() {
    private val _uiState = MutableStateFlow(ProductsUiState())
    val uiState: StateFlow<ProductsUiState> = _uiState.asStateFlow()

    init { load() }

    fun load() = viewModelScope.launch {
        val hasCachedItems = _uiState.value.allItems.isNotEmpty()
        if (!hasCachedItems) {
            _uiState.value = _uiState.value.copy(listState = ContentListUiState.Loading)
        }
        when (val result = getProductsUseCase()) {
            is AppResult.Success -> applyProducts(result.data.map { it.toUiModel() })
            is AppResult.Error -> {
                if (!hasCachedItems) {
                    _uiState.value = ProductsUiState(listState = ContentListUiState.Error(result.message))
                }
            }
            AppResult.Empty -> applyProducts(emptyList())
            AppResult.Loading -> Unit
        }
    }

    fun selectCategory(category: String?) {
        val current = _uiState.value
        if (current.selectedCategory == category) return
        val filtered = if (category == null) {
            current.allItems
        } else {
            current.allItems.filter { it.category.equals(category, ignoreCase = true) }
        }
        _uiState.value = current.copy(
            selectedCategory = category,
            filteredItems = filtered,
        )
    }

    fun retry() = load()

    private fun applyProducts(items: List<ProductUiModel>) {
        val current = _uiState.value
        val category = current.selectedCategory
        val filtered = if (category == null) {
            items
        } else {
            items.filter { it.category.equals(category, ignoreCase = true) }
        }
        val categories = items.map { it.category }.distinct().sorted()
        _uiState.value = ProductsUiState(
            listState = ContentListUiState.Success(items),
            allItems = items,
            filteredItems = filtered,
            categories = categories,
            selectedCategory = category,
        )
    }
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
