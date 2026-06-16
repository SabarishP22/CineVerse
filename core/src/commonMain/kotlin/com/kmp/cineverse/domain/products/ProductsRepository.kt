package com.kmp.cineverse.domain.products

import com.kmp.cineverse.core.common.AppResult

interface ProductsRepository {
    suspend fun getProducts(): AppResult<List<Product>>
    suspend fun getProductById(id: String): AppResult<Product>
    fun searchProducts(query: String): List<Product>
}
