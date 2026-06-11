package com.kmp.cineverse.data.mapper

import com.kmp.cineverse.data.dto.CastDto
import com.kmp.cineverse.data.dto.MovieDto
import com.kmp.cineverse.data.dto.MovieResponseDto
import com.kmp.cineverse.domain.model.Cast
import com.kmp.cineverse.domain.model.Movie
import com.kmp.cineverse.domain.model.PaginatedMovies

fun MovieResponseDto.toDomain(): PaginatedMovies = PaginatedMovies(
    movies = data.map { it.toDomain() },
    currentPage = currentPage,
    lastPage = lastPage,
    total = total,
)

fun MovieDto.toDomain(): Movie = Movie(
    id = id,
    movieId = movieId,
    title = originalTitle,
    language = originalLanguage,
    overview = overview,
    popularity = popularity,
    posterUrl = posterPath,
    backdropUrl = backdropPath,
    releaseDate = releaseDate,
    voteAverage = voteAverage,
    voteCount = voteCount,
    adult = adult != 0,
    casts = casts.map { it.toDomain() },
)

fun CastDto.toDomain(): Cast = Cast(
    id = id,
    name = name,
    character = character,
    profilePath = profilePath,
    popularity = popularity,
)
