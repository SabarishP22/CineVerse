package com.kmp.cineverse.domain.usecase

import com.kmp.cineverse.core.common.AppResult
import com.kmp.cineverse.domain.model.Movie
import com.kmp.cineverse.domain.model.PaginatedMovies
import com.kmp.cineverse.domain.repository.MovieRepository

class GetMoviesUseCase(
    private val repository: MovieRepository,
) {
    suspend operator fun invoke(page: Int = 1): AppResult<PaginatedMovies> {
        return repository.getMovies(page)
    }
}

class GetMovieDetailsUseCase(
    private val repository: MovieRepository,
) {
    suspend operator fun invoke(movieId: String): AppResult<Movie> {
        return repository.getMovieById(movieId)
    }
}

class SearchMoviesUseCase(
    private val repository: MovieRepository,
) {
    operator fun invoke(query: String): List<Movie> = repository.searchMovies(query)
}

class WarmSearchCacheUseCase(
    private val repository: MovieRepository,
) {
    suspend operator fun invoke(maxPages: Int = 100) = repository.warmSearchCache(Int.MAX_VALUE)
}

class GetSimilarMoviesUseCase(
    private val repository: MovieRepository,
) {
    suspend operator fun invoke(movie: Movie, limit: Int = 10): List<Movie> {
        val allMovies = repository.getAllCachedMovies()
        return allMovies
            .distinctBy { it.id }
            .filter { it.id != movie.id }
            .sortedByDescending { candidate ->
                var score = 0.0
                if (candidate.language == movie.language) score += 2.0
                score += (10.0 - kotlin.math.abs(candidate.voteAverage - movie.voteAverage)) / 10.0
                score += kotlin.math.min(candidate.popularity, movie.popularity) / 100.0
                score
            }
            .take(limit)
    }
}
