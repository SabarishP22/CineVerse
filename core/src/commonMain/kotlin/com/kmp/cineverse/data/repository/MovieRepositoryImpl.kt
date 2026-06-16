package com.kmp.cineverse.data.repository

import com.kmp.cineverse.core.common.AppResult
import com.kmp.cineverse.data.mapper.toDomain
import com.kmp.cineverse.data.remote.MovieApiService
import com.kmp.cineverse.domain.model.Movie
import com.kmp.cineverse.domain.model.PaginatedMovies
import com.kmp.cineverse.domain.repository.MovieRepository
import com.kmp.cineverse.domain.search.MovieSearchMatcher

class MovieRepositoryImpl(
    private val apiService: MovieApiService,
) : MovieRepository {

    private val movieCache = linkedMapOf<String, Movie>()

    override suspend fun getMovies(page: Int): AppResult<PaginatedMovies> {
        return try {
            val response = apiService.getMovies(page)
            val paginated = response.toDomain().let { page ->
                page.copy(movies = page.movies.distinctBy { it.id })
            }
            paginated.movies.forEach { movieCache[it.id] = it }
            if (paginated.movies.isEmpty()) {
                AppResult.Empty
            } else {
                AppResult.Success(paginated)
            }
        } catch (e: Exception) {
            AppResult.Error(
                message = e.message ?: "Failed to load movies",
                cause = e,
            )
        }
    }

    override suspend fun getMovieById(id: String): AppResult<Movie> {
        movieCache[id]?.let { return AppResult.Success(it) }
        return when (val result = getMovies(page = 1)) {
            is AppResult.Success -> {
                movieCache[id]?.let { AppResult.Success(it) }
                    ?: AppResult.Error("Movie not found")
            }
            is AppResult.Error -> result
            AppResult.Empty -> AppResult.Error("Movie not found")
            AppResult.Loading -> AppResult.Error("Unexpected loading state")
        }
    }

    override suspend fun getAllCachedMovies(): List<Movie> = movieCache.values.toList()

    override suspend fun warmSearchCache(maxPages: Int) {
        var page = 1
        var lastPage = 1
        while (page <= lastPage && page <= maxPages) {
            when (val result = getMovies(page)) {
                is AppResult.Success -> {
                    lastPage = result.data.lastPage
                    page = result.data.currentPage + 1
                }
                else -> break
            }
        }
    }

    override fun searchMovies(query: String): List<Movie> {
        if (query.isBlank()) return emptyList()
        return MovieSearchMatcher.search(movieCache.values, query)
    }
}
