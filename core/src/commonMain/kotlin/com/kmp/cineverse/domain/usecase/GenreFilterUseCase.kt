package com.kmp.cineverse.domain.usecase

import com.kmp.cineverse.domain.genre.GenreClassifier
import com.kmp.cineverse.domain.genre.MovieGenre
import com.kmp.cineverse.domain.model.Movie

class GenreFilterUseCase(
    private val genreClassifier: GenreClassifier = GenreClassifier(),
) {
    operator fun invoke(movies: List<Movie>, selectedGenre: MovieGenre?): List<Movie> =
        genreClassifier.filterByGenre(movies, selectedGenre)

    fun availableGenres(movies: List<Movie>): List<MovieGenre> =
        genreClassifier.availableGenres(movies)
}
