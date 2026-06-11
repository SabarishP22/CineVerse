package com.kmp.cineverse.domain.repository

import com.kmp.cineverse.core.common.AppResult
import com.kmp.cineverse.domain.model.Movie
import com.kmp.cineverse.domain.model.PaginatedMovies

interface MovieRepository {
    suspend fun getMovies(page: Int = 1): AppResult<PaginatedMovies>
    suspend fun getMovieById(id: String): AppResult<Movie>
    suspend fun getAllCachedMovies(): List<Movie>
    fun searchMovies(query: String): List<Movie>
}
