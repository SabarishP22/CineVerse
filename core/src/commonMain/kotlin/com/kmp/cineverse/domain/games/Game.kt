package com.kmp.cineverse.domain.games

data class Game(
    val id: String,
    val name: String,
    val slug: String,
    val backgroundImage: String?,
    val rating: Double,
    val released: String,
    val genres: List<String>,
    val platforms: List<String>,
    val screenshots: List<String>,
    val esrbRating: String,
    val description: String,
)

data class PaginatedGames(
    val games: List<Game>,
    val nextCursor: String?,
    val hasMore: Boolean,
)
