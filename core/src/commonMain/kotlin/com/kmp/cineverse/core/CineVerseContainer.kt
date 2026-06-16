package com.kmp.cineverse.core

import com.kmp.cineverse.core.network.createHttpClient
import com.kmp.cineverse.data.remote.MovieApiService
import com.kmp.cineverse.data.repository.MovieRepositoryImpl
import com.kmp.cineverse.domain.repository.MovieRepository
import com.kmp.cineverse.domain.usecase.GenreFilterUseCase
import com.kmp.cineverse.domain.usecase.GetMovieDetailsUseCase
import com.kmp.cineverse.domain.usecase.GetMoviesUseCase
import com.kmp.cineverse.domain.usecase.GetSimilarMoviesUseCase
import com.kmp.cineverse.domain.usecase.SearchMoviesUseCase
import com.kmp.cineverse.domain.usecase.WarmSearchCacheUseCase

class CineVerseContainer {
    private val httpClient = createHttpClient()
    private val apiService = MovieApiService(httpClient)

    val movieRepository: MovieRepository = MovieRepositoryImpl(apiService)

    val getMoviesUseCase = GetMoviesUseCase(movieRepository)
    val getMovieDetailsUseCase = GetMovieDetailsUseCase(movieRepository)
    val searchMoviesUseCase = SearchMoviesUseCase(movieRepository)
    val warmSearchCacheUseCase = WarmSearchCacheUseCase(movieRepository)
    val getSimilarMoviesUseCase = GetSimilarMoviesUseCase(movieRepository)
    val genreFilterUseCase = GenreFilterUseCase()
}
