package com.kmp.cineverse.data.mapper

import com.kmp.cineverse.data.dto.games.GameDto
import com.kmp.cineverse.data.dto.games.GamesResponseDto
import com.kmp.cineverse.domain.games.Game
import com.kmp.cineverse.domain.games.PaginatedGames

fun GamesResponseDto.toDomain(): PaginatedGames = PaginatedGames(
    games = data.map { it.toDomain() },
    nextCursor = next_cursor,
    hasMore = !next_cursor.isNullOrBlank(),
)

fun GameDto.toDomain(): Game = Game(
    id = id,
    name = name,
    slug = slug,
    backgroundImage = background_image,
    rating = rating,
    released = released,
    genres = genres.map { it.name },
    platforms = platforms.map { it.name },
    screenshots = screenshots.map { it.image_url },
    esrbRating = esrb_rating,
    description = "Explore $name — a ${genres.firstOrNull()?.name ?: "action"} title on ${platforms.joinToString { it.name }.ifBlank { "multiple platforms" }}.",
)
