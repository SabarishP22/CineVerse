package com.kmp.cineverse.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kmp.cineverse.core.common.AppResult
import com.kmp.cineverse.domain.genre.MovieGenre
import com.kmp.cineverse.domain.model.Movie
import com.kmp.cineverse.domain.usecase.GenreFilterUseCase
import com.kmp.cineverse.domain.usecase.GetMoviesUseCase
import com.kmp.cineverse.presentation.compose.ComposeListKeys
import com.kmp.cineverse.presentation.compose.dedupeDomainMoviesForCompose
import com.kmp.cineverse.presentation.compose.dedupeUiMoviesForCompose
import com.kmp.cineverse.presentation.state.HomeUiState
import com.kmp.cineverse.presentation.state.toUiModels
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel(
    private val getMoviesUseCase: GetMoviesUseCase,
    private val genreFilterUseCase: GenreFilterUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val allMovies = mutableListOf<Movie>()
    private var currentPage = 1
    private var lastPage = 1
    private var selectedCategory: String? = null
    private var filterVersion = 0

    init {
        loadMovies()
    }

    fun loadMovies() {
        viewModelScope.launch {
            val hasCachedMovies = allMovies.isNotEmpty()
            if (!hasCachedMovies) {
                _uiState.value = HomeUiState.Loading
                currentPage = 1
                allMovies.clear()
            }
            fetchPage(page = 1, replace = !hasCachedMovies)
        }
    }

    fun loadNextPage() {
        val state = _uiState.value
        if (state !is HomeUiState.Success || state.isLoadingMore || currentPage >= lastPage) return
        viewModelScope.launch {
            _uiState.update {
                if (it is HomeUiState.Success) it.copy(isLoadingMore = true) else it
            }
            fetchPage(page = currentPage + 1, replace = false)
        }
    }

    fun selectCategory(category: String?) {
        selectedCategory = when {
            category == null -> null
            selectedCategory == category -> null
            else -> category
        }
        filterVersion++
        publishSuccess()
    }

    fun retry() {
        allMovies.clear()
        currentPage = 1
        lastPage = 1
        loadMovies()
    }

    private suspend fun fetchPage(page: Int, replace: Boolean) {
        when (val result = getMoviesUseCase(page)) {
            is AppResult.Success -> {
                currentPage = result.data.currentPage
                lastPage = result.data.lastPage
                if (replace) {
                    allMovies.clear()
                }
                mergeMovies(result.data.movies)
                publishSuccess()
            }

            is AppResult.Error -> {
                _uiState.value = HomeUiState.Error(result.message)
            }

            AppResult.Empty -> {
                if (allMovies.isEmpty()) {
                    _uiState.value = HomeUiState.Error("No movies available")
                } else {
                    publishSuccess()
                }
            }

            AppResult.Loading -> Unit
        }
    }

    private fun mergeMovies(newMovies: List<Movie>) {
        if (newMovies.isEmpty()) return

        val incomingIds = newMovies.map { it.id }
        ComposeListKeys.logListDiagnostics(
            screen = "HomeViewModel",
            scope = "pagination_merge_page_$currentPage",
            ids = incomingIds,
        )

        val existingIds = allMovies.asSequence().map { it.id }.toMutableSet()
        val skippedIds = mutableListOf<String>()
        newMovies.forEach { movie ->
            if (existingIds.add(movie.id)) {
                allMovies.add(movie)
            } else {
                skippedIds.add(movie.id)
            }
        }

        if (skippedIds.isNotEmpty()) {
            println(
                "[ComposeKey] PAGINATION_DUPLICATE screen=HomeViewModel " +
                    "page=$currentPage skippedIds=$skippedIds cacheSize=${allMovies.size}",
            )
        }
    }

    private fun publishSuccess() {
        val selectedGenre = selectedCategory?.let(MovieGenre::fromDisplayName)
        val filtered = genreFilterUseCase(allMovies, selectedGenre)

        val movies = filtered.dedupeDomainMoviesForCompose(
            screen = "HomeViewModel",
            scope = "publish_success",
        )
        val categories = MovieGenre.browseable.map { it.displayName }

        val featured = movies.sortedByDescending { it.popularity }.take(8).toUiModels()
            .dedupeUiMoviesForCompose("HomeViewModel", "featured")
        val trending = movies.sortedByDescending { it.voteAverage }.take(10).toUiModels()
            .dedupeUiMoviesForCompose("HomeViewModel", "trending")
        val popular = movies.sortedByDescending { it.popularity }.take(10).toUiModels()
            .dedupeUiMoviesForCompose("HomeViewModel", "popular")
        val recentlyReleased = movies.sortedByDescending { parseReleaseYear(it.releaseDate) }.take(10)
            .toUiModels()
            .dedupeUiMoviesForCompose("HomeViewModel", "recent")

        _uiState.update {
            HomeUiState.Success(
                featured = featured,
                trending = trending,
                popular = popular,
                recentlyReleased = recentlyReleased,
                categories = categories,
                selectedCategory = selectedCategory,
                filterVersion = filterVersion,
                currentPage = currentPage,
                lastPage = lastPage,
                isLoadingMore = false,
            )
        }
    }

    private fun parseReleaseYear(releaseDate: String): Int {
        val yearRegex = Regex("""(\d{4})""")
        return yearRegex.find(releaseDate)?.value?.toIntOrNull() ?: 0
    }
}
