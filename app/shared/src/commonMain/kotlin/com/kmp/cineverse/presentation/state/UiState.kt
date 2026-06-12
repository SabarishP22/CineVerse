package com.kmp.cineverse.presentation.state

import com.kmp.cineverse.domain.model.Movie

data class MovieUiModel(
    val id: String,
    val movieId: Int,
    val title: String,
    val language: String,
    val overview: String,
    val popularity: Double,
    val posterUrl: String?,
    val backdropUrl: String?,
    val releaseDate: String,
    val voteAverage: Double,
    val voteCount: Int,
    val adult: Boolean,
)

fun Movie.toUiModel(): MovieUiModel = MovieUiModel(
    id = id,
    movieId = movieId,
    title = title,
    language = language,
    overview = overview,
    popularity = popularity,
    posterUrl = posterUrl,
    backdropUrl = backdropUrl,
    releaseDate = releaseDate,
    voteAverage = voteAverage,
    voteCount = voteCount,
    adult = adult,
)

fun List<Movie>.toUiModels(): List<MovieUiModel> = map { it.toUiModel() }

fun List<MovieUiModel>.distinctByIdPreservingOrder(): List<MovieUiModel> {
    val seen = mutableSetOf<String>()
    return filter { seen.add(it.id) }
}

sealed interface HomeUiState {
    data object Loading : HomeUiState
    data class Success(
        val featured: List<MovieUiModel>,
        val trending: List<MovieUiModel>,
        val popular: List<MovieUiModel>,
        val recentlyReleased: List<MovieUiModel>,
        val categories: List<String>,
        val selectedCategory: String?,
        val currentPage: Int,
        val lastPage: Int,
        val isLoadingMore: Boolean,
    ) : HomeUiState

    data class Error(val message: String) : HomeUiState
}

sealed interface DetailsUiState {
    data object Loading : DetailsUiState
    data class Success(
        val movie: Movie,
        val similarMovies: List<MovieUiModel>,
    ) : DetailsUiState

    data class Error(val message: String) : DetailsUiState
}

sealed interface SearchUiState {
    data object Idle : SearchUiState
    data class Results(val movies: List<MovieUiModel>, val query: String) : SearchUiState
    data object Empty : SearchUiState
}
