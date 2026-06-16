package com.kmp.cineverse.presentation.welcome

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kmp.cineverse.core.common.AppResult
import com.kmp.cineverse.domain.usecase.GetMoviesUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class WelcomeViewModel(
    private val getMoviesUseCase: GetMoviesUseCase,
) : ViewModel() {

    private val _posterUrls = MutableStateFlow<List<String>>(emptyList())
    val posterUrls: StateFlow<List<String>> = _posterUrls.asStateFlow()

    init {
        loadPosters()
    }

    private fun loadPosters() {
        viewModelScope.launch {
            when (val result = getMoviesUseCase(page = 1)) {
                is AppResult.Success -> {
                    val urls = result.data.movies
                        .mapNotNull { it.posterUrl }
                        .take(12)
                    _posterUrls.value = urls
                }
                is AppResult.Error, AppResult.Loading, AppResult.Empty -> Unit
            }
        }
    }
}
