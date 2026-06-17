package com.kmp.cineverse.presentation.users

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kmp.cineverse.core.common.AppResult
import com.kmp.cineverse.domain.usecase.GetUserDetailsUseCase
import com.kmp.cineverse.domain.usecase.GetUsersUseCase
import com.kmp.cineverse.presentation.state.ContentDetailUiState
import com.kmp.cineverse.presentation.state.ContentListUiState
import com.kmp.cineverse.presentation.state.UserUiModel
import com.kmp.cineverse.presentation.state.toUiModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class UsersViewModel(private val getUsersUseCase: GetUsersUseCase) : ViewModel() {
    private val _uiState = MutableStateFlow<ContentListUiState<UserUiModel>>(ContentListUiState.Loading)
    val uiState: StateFlow<ContentListUiState<UserUiModel>> = _uiState.asStateFlow()

    init { load() }

    fun load() = viewModelScope.launch {
        val hasCached = when (val state = _uiState.value) {
            is ContentListUiState.Success -> state.items.isNotEmpty()
            else -> false
        }
        if (!hasCached) {
            _uiState.value = ContentListUiState.Loading
        }
        when (val result = getUsersUseCase()) {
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

class UserDetailsViewModel(
    private val userId: String,
    private val getUserDetailsUseCase: GetUserDetailsUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow<ContentDetailUiState<UserUiModel>>(ContentDetailUiState.Loading)
    val uiState: StateFlow<ContentDetailUiState<UserUiModel>> = _uiState.asStateFlow()

    init { load() }

    fun load() = viewModelScope.launch {
        _uiState.value = ContentDetailUiState.Loading
        when (val result = getUserDetailsUseCase(userId)) {
            is AppResult.Success -> _uiState.value = ContentDetailUiState.Success(result.data.toUiModel())
            is AppResult.Error -> _uiState.value = ContentDetailUiState.Error(result.message)
            AppResult.Empty, AppResult.Loading -> _uiState.value = ContentDetailUiState.Error("User not found")
        }
    }

    fun retry() = load()
}
