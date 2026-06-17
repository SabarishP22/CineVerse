package com.kmp.cineverse.data.repository

import com.kmp.cineverse.core.common.AppResult
import com.kmp.cineverse.data.mapper.toDomain
import com.kmp.cineverse.data.remote.ContentApiService
import com.kmp.cineverse.domain.blogs.Blog
import com.kmp.cineverse.domain.blogs.BlogsRepository

class BlogsRepositoryImpl(
    private val apiService: ContentApiService,
) : BlogsRepository {
    private val cache = linkedMapOf<String, Blog>()

    override suspend fun getBlogs(): AppResult<List<Blog>> = try {
        if (cache.isNotEmpty()) {
            return AppResult.Success(cache.values.toList())
        }
        val blogs = apiService.getBlogs().map { it.toDomain() }
        blogs.forEach { cache[it.id] = it }
        if (blogs.isEmpty()) AppResult.Empty else AppResult.Success(blogs)
    } catch (e: Exception) {
        if (cache.isNotEmpty()) AppResult.Success(cache.values.toList())
        else AppResult.Error(e.message ?: "Failed to load blogs", e)
    }

    override suspend fun getBlogById(id: String): AppResult<Blog> {
        cache[id]?.let { return AppResult.Success(it) }
        return when (val result = getBlogs()) {
            is AppResult.Success -> cache[id]?.let { AppResult.Success(it) }
                ?: AppResult.Error("Blog not found")
            is AppResult.Error -> result
            AppResult.Empty -> AppResult.Error("Blog not found")
            AppResult.Loading -> AppResult.Error("Unexpected loading state")
        }
    }

    override fun searchBlogs(query: String): List<Blog> {
        if (query.isBlank()) return emptyList()
        val q = query.lowercase()
        return cache.values.filter {
            it.title.lowercase().contains(q) ||
                it.summary.lowercase().contains(q) ||
                it.category.lowercase().contains(q)
        }
    }
}
