package com.kmp.cineverse.domain.users

import com.kmp.cineverse.core.common.AppResult

interface UsersRepository {
    suspend fun getUsers(): AppResult<List<User>>
    suspend fun getUserById(id: String): AppResult<User>
    fun searchUsers(query: String): List<User>
}
