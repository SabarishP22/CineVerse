package com.kmp.cineverse.data.mapper

import com.kmp.cineverse.data.dto.blogs.BlogDto
import com.kmp.cineverse.domain.blogs.Blog
import com.kmp.cineverse.domain.blogs.BlogAuthor

fun BlogDto.toDomain(): Blog = Blog(
    id = id,
    title = title,
    subtitle = subtitle,
    summary = summary,
    category = category,
    featuredImage = featured_image,
    mainContent = main_content,
    author = user?.let {
        BlogAuthor(
            id = it.id,
            name = listOf(it.first_name, it.last_name).filter { n -> n.isNotBlank() }.joinToString(" "),
            profilePic = it.profile_pic,
        )
    },
    createdAt = created_at,
    readTimeMinutes = estimateReadTime(main_content),
)

private fun estimateReadTime(html: String): Int {
    val words = stripHtml(html).split(Regex("\\s+")).count { it.isNotBlank() }
    return (words / 200).coerceAtLeast(1)
}

fun stripHtml(html: String): String =
    html.replace(Regex("<[^>]*>"), " ").replace(Regex("\\s+"), " ").trim()
