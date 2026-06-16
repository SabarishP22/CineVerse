package com.kmp.cineverse.domain.blogs

data class BlogAuthor(
    val id: String,
    val name: String,
    val profilePic: String?,
)

data class Blog(
    val id: String,
    val title: String,
    val subtitle: String,
    val summary: String,
    val category: String,
    val featuredImage: String?,
    val mainContent: String,
    val author: BlogAuthor?,
    val createdAt: String,
    val readTimeMinutes: Int,
)
