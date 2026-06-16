package com.kmp.cineverse.domain.genre

import com.kmp.cineverse.domain.model.Cast
import com.kmp.cineverse.domain.model.Movie
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GenreClassifierTest {

    private val classifier = GenreClassifier()

    @Test
    fun classify_matchesHorrorKeywords() {
        val movie = sampleMovie(
            title = "Night Terror",
            overview = "A haunted house unleashes horror on its guests.",
        )

        assertEquals(MovieGenre.Horror, classifier.classify(movie))
    }

    @Test
    fun classify_matchesActionKeywords() {
        val movie = sampleMovie(
            title = "Combat Zone",
            overview = "A soldier leads a mission behind enemy lines.",
        )

        assertEquals(MovieGenre.Action, classifier.classify(movie))
    }

    @Test
    fun classify_returnsNullWhenNoKeywordsMatch() {
        val movie = sampleMovie(
            title = "Quiet Afternoon",
            overview = "A reflective drama about everyday life.",
        )

        assertNull(classifier.classify(movie))
    }

    @Test
    fun classify_usesHighestScoreWhenMultipleGenresMatch() {
        val movie = sampleMovie(
            title = "Haunted Combat",
            overview = "Soldiers fight demons in a horror war zone.",
        )

        val genre = classifier.classify(movie)
        assertTrue(genre == MovieGenre.Horror || genre == MovieGenre.Action)
    }

    @Test
    fun classify_usesCastInformation() {
        val movie = sampleMovie(
            title = "The Case",
            overview = "A detective unravels a mystery through a criminal investigation.",
            casts = listOf(
                Cast(
                    id = "1",
                    name = "Jane Doe",
                    character = "Detective",
                    profilePath = null,
                    popularity = 1.0,
                ),
            ),
        )

        assertEquals(MovieGenre.Thriller, classifier.classify(movie))
    }

    @Test
    fun filterByGenre_returnsAllMoviesWhenGenreIsNull() {
        val movies = listOf(
            sampleMovie(title = "One"),
            sampleMovie(title = "Two"),
        )

        assertEquals(movies, classifier.filterByGenre(movies, genre = null))
    }

    @Test
    fun filterByGenre_returnsOnlyMoviesInSelectedGenre() {
        val horrorMovie = sampleMovie(title = "Ghost Town", overview = "Pure horror.")
        val actionMovie = sampleMovie(title = "Combat Zone", overview = "Nonstop action.")
        val movies = listOf(horrorMovie, actionMovie)

        val filtered = classifier.filterByGenre(movies, MovieGenre.Horror)

        assertEquals(1, filtered.size)
        assertEquals(horrorMovie.id, filtered.single().id)
    }

    @Test
    fun browseableGenres_containsRequiredCategories() {
        val names = MovieGenre.browseable.map { it.displayName }

        assertTrue("Action" in names)
        assertTrue("Horror" in names)
        assertTrue("Thriller" in names)
        assertTrue("Comedy" in names)
        assertTrue("Animation" in names)
    }

    @Test
    fun availableGenres_returnsOnlyGenresPresentInMovieCache() {
        val movies = listOf(
            sampleMovie(title = "Combat Zone", overview = "Nonstop action."),
            sampleMovie(title = "Ghost Town", overview = "Pure horror."),
        )

        val available = classifier.availableGenres(movies)

        assertEquals(2, available.size)
        assertTrue(MovieGenre.Action in available)
        assertTrue(MovieGenre.Horror in available)
        assertTrue(MovieGenre.Animation !in available)
    }

    private fun sampleMovie(
        title: String = "Sample Movie",
        overview: String = "Sample overview.",
        casts: List<Cast> = emptyList(),
    ): Movie = Movie(
        id = "movie-${title.hashCode()}",
        movieId = title.hashCode(),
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
        casts = casts,
    )
}
