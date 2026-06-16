package com.kmp.cineverse.data.dto.blogs

import kotlinx.serialization.Serializable

@Serializable
data class BlogDto(
    val id: String,
    val user_id: String = "",
    val title: String = "",
    val subtitle: String = "",
    val summary: String = "",
    val category: String = "",
    val featured_image: String? = null,
    val main_content: String = "",
    val created_at: String = "",
    val user: BlogUserDto? = null,
)

@Serializable
data class BlogUserDto(
    val id: String = "",
    val first_name: String = "",
    val last_name: String = "",
    val profile_pic: String? = null,
)
