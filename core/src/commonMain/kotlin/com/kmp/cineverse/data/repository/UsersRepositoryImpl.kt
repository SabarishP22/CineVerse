package com.kmp.cineverse.data.repository

import com.kmp.cineverse.core.common.AppResult
import com.kmp.cineverse.data.mapper.toDomain
import com.kmp.cineverse.data.remote.ContentApiService
import com.kmp.cineverse.domain.users.User
import com.kmp.cineverse.domain.users.UsersRepository

class UsersRepositoryImpl(
    private val apiService: ContentApiService,
) : UsersRepository {
    private val cache = linkedMapOf<String, User>()

    override suspend fun getUsers(): AppResult<List<User>> = try {
        if (cache.isNotEmpty()) {
            return AppResult.Success(cache.values.toList())
        }
        val users = apiService.getUsers().map { it.toDomain() }
        users.forEach { cache[it.id] = it }
        if (users.isEmpty()) AppResult.Empty else AppResult.Success(users)
    } catch (e: Exception) {
        AppResult.Error(e.message ?: "Failed to load users", e)
    }

    override suspend fun getUserById(id: String): AppResult<User> {
        cache[id]?.let { return AppResult.Success(it) }
        return when (val result = getUsers()) {
            is AppResult.Success -> cache[id]?.let { AppResult.Success(it) }
                ?: AppResult.Error("User not found")
            is AppResult.Error -> result
            AppResult.Empty -> AppResult.Error("User not found")
            AppResult.Loading -> AppResult.Error("Unexpected loading state")
        }
    }

    override fun searchUsers(query: String): List<User> {
        if (query.isBlank()) return emptyList()
        val q = query.lowercase()
        return cache.values.filter {
            it.fullName.lowercase().contains(q) ||
                it.email.lowercase().contains(q) ||
                it.company.lowercase().contains(q)
        }
    }
}
