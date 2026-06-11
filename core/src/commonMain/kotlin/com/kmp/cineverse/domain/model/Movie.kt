package com.kmp.cineverse.domain.model

data class Movie(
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
    val casts: List<Cast>,
)

data class PaginatedMovies(
    val movies: List<Movie>,
    val currentPage: Int,
    val lastPage: Int,
    val total: Int,
)
