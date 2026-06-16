package com.kmp.cineverse.domain.blogs

import com.kmp.cineverse.core.common.AppResult

interface BlogsRepository {
    suspend fun getBlogs(): AppResult<List<Blog>>
    suspend fun getBlogById(id: String): AppResult<Blog>
    fun searchBlogs(query: String): List<Blog>
}
