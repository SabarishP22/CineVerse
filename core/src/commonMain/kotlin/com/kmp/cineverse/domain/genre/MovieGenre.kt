package com.kmp.cineverse.domain.genre

enum class MovieGenre(val displayName: String) {
    Action("Action"),
    Horror("Horror"),
    Thriller("Thriller"),
    Comedy("Comedy"),
    Animation("Animation"),
    ;

    companion object {
        val browseable: List<MovieGenre> = entries

        fun fromDisplayName(name: String): MovieGenre? =
            entries.find { it.displayName.equals(name, ignoreCase = true) }
    }
}
