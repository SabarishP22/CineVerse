package com.kmp.cineverse.domain.games

import com.kmp.cineverse.core.common.AppResult

interface GamesRepository {
    suspend fun getGames(cursor: String? = null): AppResult<PaginatedGames>
    suspend fun getGameById(id: String): AppResult<Game>
    fun searchGames(query: String): List<Game>
}
