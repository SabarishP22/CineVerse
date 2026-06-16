package com.kmp.cineverse.presentation.saved

import com.kmp.cineverse.presentation.state.MovieUiModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class SavedMoviesStore {
    private val _savedIds = MutableStateFlow<Set<String>>(emptySet())
    val savedIds: StateFlow<Set<String>> = _savedIds.asStateFlow()

    private val _savedMovies = MutableStateFlow<List<MovieUiModel>>(emptyList())
    val savedMovies: StateFlow<List<MovieUiModel>> = _savedMovies.asStateFlow()

    fun isSaved(movieId: String): Boolean = movieId in _savedIds.value

    fun toggle(movie: MovieUiModel) {
        if (isSaved(movie.id)) {
            remove(movie.id)
        } else {
            add(movie)
        }
    }

    fun add(movie: MovieUiModel) {
        _savedIds.update { it + movie.id }
        _savedMovies.update { current ->
            if (current.any { it.id == movie.id }) current else current + movie
        }
    }

    fun remove(movieId: String) {
        _savedIds.update { it - movieId }
        _savedMovies.update { current -> current.filterNot { it.id == movieId } }
    }
}
