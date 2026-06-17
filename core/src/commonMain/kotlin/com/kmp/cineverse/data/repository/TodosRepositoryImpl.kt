package com.kmp.cineverse.data.repository

import com.kmp.cineverse.core.common.AppResult
import com.kmp.cineverse.data.mapper.toDomain
import com.kmp.cineverse.data.remote.ContentApiService
import com.kmp.cineverse.domain.todos.Todo
import com.kmp.cineverse.domain.todos.TodosRepository

class TodosRepositoryImpl(
    private val apiService: ContentApiService,
) : TodosRepository {
    private var cache: List<Todo> = emptyList()

    override suspend fun getTodos(): AppResult<List<Todo>> = try {
        if (cache.isNotEmpty()) {
            return AppResult.Success(cache)
        }
        val todos = apiService.getTodos().map { it.toDomain() }
        cache = todos
        if (todos.isEmpty()) AppResult.Empty else AppResult.Success(todos)
    } catch (e: Exception) {
        if (cache.isNotEmpty()) AppResult.Success(cache)
        else AppResult.Error(e.message ?: "Failed to load todos", e)
    }
}
