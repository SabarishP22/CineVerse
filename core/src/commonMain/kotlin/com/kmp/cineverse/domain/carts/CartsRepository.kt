package com.kmp.cineverse.domain.carts

import com.kmp.cineverse.core.common.AppResult

interface CartsRepository {
    suspend fun getCarts(): AppResult<List<Cart>>
}
