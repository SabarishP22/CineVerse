package com.kmp.cineverse.data.repository

import com.kmp.cineverse.core.common.AppResult
import com.kmp.cineverse.data.mapper.toCarts
import com.kmp.cineverse.data.remote.ContentApiService
import com.kmp.cineverse.domain.carts.Cart
import com.kmp.cineverse.domain.carts.CartsRepository

class CartsRepositoryImpl(
    private val apiService: ContentApiService,
) : CartsRepository {
    private var cache: List<Cart> = emptyList()

    override suspend fun getCarts(): AppResult<List<Cart>> = try {
        if (cache.isNotEmpty()) {
            return AppResult.Success(cache)
        }
        val carts = apiService.getCarts().toCarts()
        cache = carts
        if (carts.isEmpty()) AppResult.Empty else AppResult.Success(carts)
    } catch (e: Exception) {
        if (cache.isNotEmpty()) AppResult.Success(cache)
        else AppResult.Error(e.message ?: "Failed to load carts", e)
    }
}
