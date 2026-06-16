package com.kmp.cineverse.domain.genre

import com.kmp.cineverse.domain.model.Movie

class GenreClassifier {

    private val keywordRules: Map<MovieGenre, List<String>> = mapOf(
        MovieGenre.Action to listOf(
            "fight", "war", "gun", "soldier", "mission", "combat", "revenge", "police",
            "action", "battle", "explosion", "agent", "assassin", "rescue", "army",
        ),
        MovieGenre.Horror to listOf(
            "ghost", "haunted", "demon", "evil", "horror", "possessed", "curse", "monster",
            "zombie", "vampire", "terror", "nightmare", "undead", "supernatural", "witch",
        ),
        MovieGenre.Thriller to listOf(
            "mystery", "crime", "investigation", "killer", "suspense", "chase", "conspiracy",
            "thriller", "detective", "murder", "betrayal", "hostage", "stalk", "serial",
        ),
        MovieGenre.Comedy to listOf(
            "funny", "comedy", "humor", "family comedy", "friendship", "hilarious",
            "laugh", "rom-com", "romcom", "wedding", "party", "prank", "awkward",
        ),
        MovieGenre.Animation to listOf(
            "animation", "animated", "cartoon", "anime", "pixar", "disney",
            "manga", "ghibli", "dreamworks", "stop-motion", "stop motion",
        ),
    )

    fun classify(movie: Movie): MovieGenre? {
        val text = buildClassificationText(movie)
        val scores = MovieGenre.browseable.associateWith { genre ->
            scoreGenre(text, genre)
        }
        val best = scores.maxByOrNull { it.value } ?: return null
        return best.value.takeIf { it > 0 }?.let { best.key }
    }

    fun filterByGenre(movies: List<Movie>, genre: MovieGenre?): List<Movie> {
        if (genre == null) return movies
        return movies.filter { classify(it) == genre }
    }

    fun availableGenres(movies: List<Movie>): List<MovieGenre> =
        MovieGenre.browseable.filter { genre -> movies.any { classify(it) == genre } }

    private fun buildClassificationText(movie: Movie): String {
        val castText = movie.casts.joinToString(" ") { "${it.name} ${it.character}" }
        return "${movie.title} ${movie.overview} $castText".lowercase()
    }

    private fun scoreGenre(text: String, genre: MovieGenre): Int {
        val keywords = keywordRules[genre].orEmpty()
        return keywords.sumOf { keyword -> countKeywordMatches(text, keyword) }
    }

    private fun countKeywordMatches(text: String, keyword: String): Int {
        if (keyword.contains(' ')) {
            return if (text.contains(keyword)) 1 else 0
        }
        val pattern = Regex("""\b${Regex.escape(keyword)}\b""")
        return pattern.findAll(text).count().coerceAtMost(3)
    }
}
