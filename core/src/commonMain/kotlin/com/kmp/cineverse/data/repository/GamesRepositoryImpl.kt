package com.kmp.cineverse.data.repository

import com.kmp.cineverse.core.common.AppResult
import com.kmp.cineverse.data.mapper.toDomain
import com.kmp.cineverse.data.remote.ContentApiService
import com.kmp.cineverse.domain.games.Game
import com.kmp.cineverse.domain.games.GamesRepository
import com.kmp.cineverse.domain.games.PaginatedGames

class GamesRepositoryImpl(
    private val apiService: ContentApiService,
) : GamesRepository {
    private val cache = linkedMapOf<String, Game>()

    override suspend fun getGames(cursor: String?): AppResult<PaginatedGames> = try {
        val response = apiService.getGames(cursor).toDomain()
        response.games.forEach { cache[it.id] = it }
        if (response.games.isEmpty() && cursor == null) AppResult.Empty
        else AppResult.Success(response)
    } catch (e: Exception) {
        AppResult.Error(e.message ?: "Failed to load games", e)
    }

    override suspend fun getGameById(id: String): AppResult<Game> {
        cache[id]?.let { return AppResult.Success(it) }
        return when (val result = getGames(null)) {
            is AppResult.Success -> cache[id]?.let { AppResult.Success(it) }
                ?: AppResult.Error("Game not found")
            is AppResult.Error -> result
            AppResult.Empty -> AppResult.Error("Game not found")
            AppResult.Loading -> AppResult.Error("Unexpected loading state")
        }
    }

    override fun searchGames(query: String): List<Game> {
        if (query.isBlank()) return emptyList()
        val q = query.lowercase()
        return cache.values.filter {
            it.name.lowercase().contains(q) ||
                it.genres.any { g -> g.lowercase().contains(q) }
        }
    }
}
