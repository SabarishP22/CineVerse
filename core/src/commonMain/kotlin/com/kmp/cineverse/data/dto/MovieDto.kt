package com.kmp.cineverse.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MovieResponseDto(
    @SerialName("current_page") val currentPage: Int = 1,
    val data: List<MovieDto> = emptyList(),
    @SerialName("last_page") val lastPage: Int = 1,
    val total: Int = 0,
    @SerialName("per_page") val perPage: Int = 20,
)

@Serializable
data class MovieDto(
    val id: String,
    @SerialName("movie_id") val movieId: Int,
    @SerialName("original_title") val originalTitle: String,
    @SerialName("original_language") val originalLanguage: String,
    val overview: String = "",
    val popularity: Double = 0.0,
    @SerialName("poster_path") val posterPath: String? = null,
    @SerialName("backdrop_path") val backdropPath: String? = null,
    @SerialName("release_date") val releaseDate: String = "",
    @SerialName("vote_average") val voteAverage: Double = 0.0,
    @SerialName("vote_count") val voteCount: Int = 0,
    val adult: Int = 0,
    val casts: List<CastDto> = emptyList(),
)

@Serializable
data class CastDto(
    val id: String,
    @SerialName("movie_id") val movieId: Int = 0,
    val name: String,
    @SerialName("original_name") val originalName: String? = null,
    val popularity: Double = 0.0,
    @SerialName("profile_path") val profilePath: String? = null,
    val character: String = "",
)
