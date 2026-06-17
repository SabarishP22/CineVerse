package com.kmp.cineverse.presentation.blogs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kmp.cineverse.core.common.AppResult
import com.kmp.cineverse.domain.usecase.GetBlogDetailsUseCase
import com.kmp.cineverse.domain.usecase.GetBlogsUseCase
import com.kmp.cineverse.presentation.state.BlogUiModel
import com.kmp.cineverse.presentation.state.ContentDetailUiState
import com.kmp.cineverse.presentation.state.ContentListUiState
import com.kmp.cineverse.presentation.state.toUiModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class BlogsUiState(
    val listState: ContentListUiState<BlogUiModel> = ContentListUiState.Loading,
    val featured: BlogUiModel? = null,
    val articles: List<BlogUiModel> = emptyList(),
)

class BlogsViewModel(private val getBlogsUseCase: GetBlogsUseCase) : ViewModel() {
    private val _uiState = MutableStateFlow(BlogsUiState())
    val uiState: StateFlow<BlogsUiState> = _uiState.asStateFlow()

    init { load() }

    fun load() = viewModelScope.launch {
        val hasCached = _uiState.value.articles.isNotEmpty() || _uiState.value.featured != null
        if (!hasCached) {
            _uiState.value = BlogsUiState(listState = ContentListUiState.Loading)
        }
        when (val result = getBlogsUseCase()) {
            is AppResult.Success -> {
                val items = result.data.map { it.toUiModel() }
                _uiState.value = BlogsUiState(
                    listState = ContentListUiState.Success(items),
                    featured = items.firstOrNull(),
                    articles = items.drop(1),
                )
            }
            is AppResult.Error -> {
                if (!hasCached) {
                    _uiState.value = BlogsUiState(listState = ContentListUiState.Error(result.message))
                }
            }
            AppResult.Empty -> _uiState.value = BlogsUiState(listState = ContentListUiState.Success(emptyList()))
            AppResult.Loading -> Unit
        }
    }

    fun retry() = load()
}

class BlogDetailsViewModel(
    private val blogId: String,
    private val getBlogDetailsUseCase: GetBlogDetailsUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow<ContentDetailUiState<com.kmp.cineverse.domain.blogs.Blog>>(ContentDetailUiState.Loading)
    val uiState: StateFlow<ContentDetailUiState<com.kmp.cineverse.domain.blogs.Blog>> = _uiState.asStateFlow()

    init { load() }

    fun load() = viewModelScope.launch {
        _uiState.value = ContentDetailUiState.Loading
        when (val result = getBlogDetailsUseCase(blogId)) {
            is AppResult.Success -> _uiState.value = ContentDetailUiState.Success(result.data)
            is AppResult.Error -> _uiState.value = ContentDetailUiState.Error(result.message)
            AppResult.Empty, AppResult.Loading -> _uiState.value = ContentDetailUiState.Error("Blog not found")
        }
    }

    fun retry() = load()
}
