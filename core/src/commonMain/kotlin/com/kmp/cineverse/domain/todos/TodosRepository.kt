package com.kmp.cineverse.domain.todos

import com.kmp.cineverse.core.common.AppResult

interface TodosRepository {
    suspend fun getTodos(): AppResult<List<Todo>>
}
