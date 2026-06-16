package com.kmp.cineverse.domain.usecase

import com.kmp.cineverse.domain.genre.MovieGenre
import com.kmp.cineverse.domain.genre.MovieGenreMapper
import com.kmp.cineverse.domain.model.Movie

class FilterMoviesByGenreUseCase {
    operator fun invoke(movies: List<Movie>, selectedGenre: MovieGenre?): List<Movie> =
        MovieGenreMapper.filterByGenre(movies, selectedGenre)
}
