package com.kmp.cineverse.data.dto.photos

import kotlinx.serialization.Serializable

@Serializable
data class PhotoDto(
    val id: String,
    val caption: String = "",
    val photo_url: String = "",
)
