package com.kmp.cineverse.data.dto.games

import kotlinx.serialization.Serializable

@Serializable
data class GamesResponseDto(
    val data: List<GameDto> = emptyList(),
    val next_cursor: String? = null,
    val next_page_url: String? = null,
)

@Serializable
data class GameDto(
    val id: String,
    val slug: String = "",
    val name: String = "",
    val released: String = "",
    val background_image: String? = null,
    val rating: Double = 0.0,
    val esrb_rating: String = "",
    val genres: List<GameGenreDto> = emptyList(),
    val platforms: List<GamePlatformDto> = emptyList(),
    val screenshots: List<GameScreenshotDto> = emptyList(),
)

@Serializable
data class GameGenreDto(val name: String = "")

@Serializable
data class GamePlatformDto(val name: String = "")

@Serializable
data class GameScreenshotDto(val image_url: String = "")
