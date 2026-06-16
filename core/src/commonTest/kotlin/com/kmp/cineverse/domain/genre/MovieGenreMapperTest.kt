package com.kmp.cineverse.domain.genre

import com.kmp.cineverse.domain.model.Movie
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MovieGenreMapperTest {

    @Test
    fun resolveGenre_usesDeterministicMappingForSameMovieId() {
        val movie = sampleMovie(movieId = 42, title = "Unknown Title", overview = "A quiet drama.")

        val first = MovieGenreMapper.resolveGenre(movie)
        val second = MovieGenreMapper.resolveGenre(movie.copy(title = "Renamed"))

        assertEquals(first, second)
    }

    @Test
    fun resolveGenre_matchesHorrorKeywordsBeforeDeterministicFallback() {
        val movie = sampleMovie(
            movieId = 4,
            title = "Night Terror",
            overview = "A haunted house unleashes horror on its guests.",
        )

        assertEquals(MovieGenre.Horror, MovieGenreMapper.resolveGenre(movie))
    }

    @Test
    fun filterByGenre_returnsAllMoviesWhenGenreIsNull() {
        val movies = listOf(
            sampleMovie(movieId = 1),
            sampleMovie(movieId = 2),
        )

        assertEquals(movies, MovieGenreMapper.filterByGenre(movies, genre = null))
    }

    @Test
    fun filterByGenre_returnsOnlyMoviesInSelectedGenre() {
        val horrorMovie = sampleMovie(movieId = 10, title = "Ghost Town", overview = "Pure horror.")
        val actionMovie = sampleMovie(movieId = 11, title = "Combat Zone", overview = "Nonstop action.")
        val movies = listOf(horrorMovie, actionMovie)

        val filtered = MovieGenreMapper.filterByGenre(movies, MovieGenre.Horror)

        assertEquals(1, filtered.size)
        assertEquals(horrorMovie.id, filtered.single().id)
    }

    @Test
    fun browseableGenres_containsRequiredCategories() {
        val names = MovieGenre.browseable.map { it.displayName }

        assertTrue("Action" in names)
        assertTrue("Horror" in names)
        assertTrue("Romantic" in names)
        assertTrue("Cartoon" in names)
        assertTrue("Anime" in names)
    }

    @Test
    fun availableGenres_returnsOnlyGenresPresentInMovieCache() {
        val movies = listOf(
            sampleMovie(movieId = 0, title = "Combat Zone", overview = "Nonstop action."),
            sampleMovie(movieId = 1, title = "Ghost Town", overview = "Pure horror."),
        )

        val available = MovieGenreMapper.availableGenres(movies)

        assertEquals(2, available.size)
        assertTrue(MovieGenre.Action in available)
        assertTrue(MovieGenre.Horror in available)
        assertTrue(MovieGenre.Anime !in available)
    }

    private fun sampleMovie(
        movieId: Int,
        title: String = "Sample Movie",
        overview: String = "Sample overview.",
    ): Movie = Movie(
        id = "movie-$movieId",
        movieId = movieId,
        title = title,
        language = "en",
        overview = overview,
        popularity = 10.0,
        posterUrl = null,
        backdropUrl = null,
        releaseDate = "2024-01-01",
        voteAverage = 7.5,
        voteCount = 100,
        adult = false,
        casts = emptyList(),
    )
}
