package com.kmp.cineverse.core.utils

import com.kmp.cineverse.domain.model.Movie

fun Movie.displayRating(): String {
    val rounded = (voteAverage * 10).toInt() / 10.0
    val whole = rounded.toInt()
    val fraction = ((rounded - whole) * 10).toInt()
    return if (fraction == 0) "$whole.0" else "$whole.$fraction"
}

fun Movie.displayYear(): String {
    val yearRegex = Regex("""(\d{4})""")
    return yearRegex.find(releaseDate)?.value ?: releaseDate.take(4)
}

fun String.toInitials(): String {
    return split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
}

fun greetingForHour(hour: Int): String = when (hour) {
    in 5..11 -> "Good Morning"
    in 12..16 -> "Good Afternoon"
    in 17..20 -> "Good Evening"
    else -> "Good Night"
}
