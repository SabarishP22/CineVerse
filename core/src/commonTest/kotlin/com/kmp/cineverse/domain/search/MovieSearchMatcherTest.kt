package com.kmp.cineverse.domain.search

import com.kmp.cineverse.domain.model.Movie
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MovieSearchMatcherTest {

    @Test
    fun search_matchesPartialTitle() {
        val avengers = sampleMovie(title = "The Avengers", overview = "Earth's mightiest heroes assemble.")
        val other = sampleMovie(title = "Quiet Drama", overview = "A slow character study.")

        val results = MovieSearchMatcher.search(listOf(other, avengers), query = "aven")

        assertEquals(1, results.size)
        assertEquals(avengers.id, results.single().id)
    }

    @Test
    fun search_doesNotMatchOverviewSubstringsInsideWords() {
        val adventureMovie = sampleMovie(
            title = "Shanghai Knights",
            overview = "An action-packed adventure across continents.",
        )

        val results = MovieSearchMatcher.search(listOf(adventureMovie), query = "aven")

        assertTrue(results.isEmpty())
    }

    @Test
    fun search_matchesExactOverviewToken() {
        val movie = sampleMovie(
            title = "Hidden Gem",
            overview = "Fans call this film an aven for lost hope.",
        )

        val results = MovieSearchMatcher.search(listOf(movie), query = "aven")

        assertEquals(1, results.size)
        assertEquals(movie.id, results.single().id)
    }

    @Test
    fun search_sortsTitleMatchesFirst() {
        val overviewMatch = sampleMovie(title = "Hidden Gem", overview = "Story of an aven rising.")
        val titleMatch = sampleMovie(title = "Avenging Soul", overview = "A quiet drama.")

        val results = MovieSearchMatcher.search(listOf(overviewMatch, titleMatch), query = "aven")

        assertEquals(2, results.size)
        assertEquals(titleMatch.id, results.first().id)
    }

    private fun sampleMovie(
        title: String,
        overview: String,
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
        casts = emptyList(),
    )
}
