package com.kmp.cineverse.data.repository

import com.kmp.cineverse.core.common.AppResult
import com.kmp.cineverse.data.mapper.toDomain
import com.kmp.cineverse.data.remote.MovieApiService
import com.kmp.cineverse.domain.model.Movie
import com.kmp.cineverse.domain.model.PaginatedMovies
import com.kmp.cineverse.domain.repository.MovieRepository
import com.kmp.cineverse.domain.search.MovieSearchMatcher
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class MovieRepositoryImpl(
    private val apiService: MovieApiService,
) : MovieRepository {

    private val movieCache = linkedMapOf<String, Movie>()
    private val pageCache = linkedMapOf<Int, PaginatedMovies>()
    private val fetchMutex = Mutex()

    override suspend fun getMovies(page: Int): AppResult<PaginatedMovies> {
        pageCache[page]?.let { return paginatedResult(it) }

        return fetchMutex.withLock {
            pageCache[page]?.let { return paginatedResult(it) }

            try {
                val response = apiService.getMovies(page)
                val paginated = response.toDomain().let { domainPage ->
                    domainPage.copy(movies = domainPage.movies.distinctBy { it.id })
                }
                pageCache[page] = paginated
                paginated.movies.forEach { movieCache[it.id] = it }
                paginatedResult(paginated)
            } catch (e: Exception) {
                AppResult.Error(
                    message = e.message ?: "Failed to load movies",
                    cause = e,
                )
            }
        }
    }

    override suspend fun getMovieById(id: String): AppResult<Movie> {
        movieCache[id]?.let { return AppResult.Success(it) }

        var page = 1
        var lastPage = 1
        while (page <= lastPage) {
            when (val result = getMovies(page)) {
                is AppResult.Success -> {
                    lastPage = result.data.lastPage
                    movieCache[id]?.let { return AppResult.Success(it) }
                    page = result.data.currentPage + 1
                }
                is AppResult.Error -> return result
                AppResult.Empty -> break
                AppResult.Loading -> return AppResult.Error("Unexpected loading state")
            }
        }

        return AppResult.Error("Movie not found")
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

    private fun paginatedResult(paginated: PaginatedMovies): AppResult<PaginatedMovies> {
        return if (paginated.movies.isEmpty()) {
            AppResult.Empty
        } else {
            AppResult.Success(paginated)
        }
    }
}
