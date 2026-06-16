package com.kmp.cineverse.domain.search

import com.kmp.cineverse.domain.model.Movie

object MovieSearchMatcher {

    fun search(
        movies: Collection<Movie>,
        query: String,
    ): List<Movie> {

        val normalizedQuery = query
            .trim()
            .lowercase()

        if (normalizedQuery.isBlank()) {
            return emptyList()
        }

        return movies
            .mapNotNull { movie ->
                val score = score(movie, normalizedQuery)
                if (score > 0) movie to score else null
            }
            .sortedWith(
                compareByDescending<Pair<Movie, Int>> { it.second }
                    .thenByDescending { it.first.voteAverage }
                    .thenBy { it.first.title }
            )
            .map { it.first }
    }

    private fun score(
        movie: Movie,
        query: String,
    ): Int {

        var score = 0

        val title = movie.title.lowercase()
        val overview = movie.overview.lowercase()
        val language = movie.language.lowercase()

        when {
            title == query -> score += 1000
            title.startsWith(query) -> score += 900
            title.contains(query) -> score += 800
        }

        if (overview.contains(query)) {
            score += 400
        }

        if (language.contains(query)) {
            score += 200
        }

        movie.casts.forEach { cast ->

            if (cast.name.lowercase().contains(query)) {
                score += 300
            }

            if (cast.character.lowercase().contains(query)) {
                score += 250
            }
        }

        return score
    }
}