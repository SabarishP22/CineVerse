package com.kmp.cineverse.domain.genre

import com.kmp.cineverse.domain.model.Movie

object MovieGenreMapper {

    private val keywordRules: List<Pair<MovieGenre, List<String>>> = listOf(
        MovieGenre.Horror to listOf("horror", "ghost", "zombie", "terror", "haunted", "demon"),
        MovieGenre.Romantic to listOf("romance", "romantic", "love", "wedding", "heart"),
        MovieGenre.Anime to listOf("anime", "manga", "naruto", "pokemon", "ghibli"),
        MovieGenre.Cartoon to listOf("cartoon", "animated", "pixar", "animation"),
        MovieGenre.Action to listOf("action", "fight", "battle", "war", "combat", "mission"),
    )

    fun resolveGenre(movie: Movie): MovieGenre {
        matchByKeywords(movie)?.let { return it }
        return deterministicGenre(movie.movieId)
    }

    fun filterByGenre(movies: List<Movie>, genre: MovieGenre?): List<Movie> {
        if (genre == null) return movies
        return movies.filter { resolveGenre(it) == genre }
    }

    fun availableGenres(movies: List<Movie>): List<MovieGenre> =
        MovieGenre.browseable.filter { genre -> movies.any { resolveGenre(it) == genre } }

    private fun matchByKeywords(movie: Movie): MovieGenre? {
        val text = "${movie.title} ${movie.overview}".lowercase()
        return keywordRules.firstOrNull { (_, keywords) ->
            keywords.any { keyword -> keyword in text }
        }?.first
    }

    private fun deterministicGenre(movieId: Int): MovieGenre {
        val index = ((movieId % MovieGenre.entries.size) + MovieGenre.entries.size) % MovieGenre.entries.size
        return MovieGenre.entries[index]
    }
}
