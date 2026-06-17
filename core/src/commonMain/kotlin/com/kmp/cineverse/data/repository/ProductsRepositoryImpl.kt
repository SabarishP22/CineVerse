package com.kmp.cineverse.data.repository

import com.kmp.cineverse.core.common.AppResult
import com.kmp.cineverse.data.mapper.toDomain
import com.kmp.cineverse.data.remote.ContentApiService
import com.kmp.cineverse.domain.products.Product
import com.kmp.cineverse.domain.products.ProductsRepository

class ProductsRepositoryImpl(
    private val apiService: ContentApiService,
) : ProductsRepository {
    private val cache = linkedMapOf<String, Product>()

    override suspend fun getProducts(): AppResult<List<Product>> = try {
        if (cache.isNotEmpty()) {
            return AppResult.Success(cache.values.toList())
        }
        val products = apiService.getProducts().map { it.toDomain() }
        products.forEach { cache[it.id] = it }
        if (products.isEmpty()) AppResult.Empty else AppResult.Success(products)
    } catch (e: Exception) {
        AppResult.Error(e.message ?: "Failed to load products", e)
    }

    override suspend fun getProductById(id: String): AppResult<Product> {
        cache[id]?.let { return AppResult.Success(it) }
        return when (val result = getProducts()) {
            is AppResult.Success -> cache[id]?.let { AppResult.Success(it) }
                ?: AppResult.Error("Product not found")
            is AppResult.Error -> result
            AppResult.Empty -> AppResult.Error("Product not found")
            AppResult.Loading -> AppResult.Error("Unexpected loading state")
        }
    }

    override fun searchProducts(query: String): List<Product> {
        if (query.isBlank()) return emptyList()
        val q = query.lowercase()
        return cache.values.filter {
            it.name.lowercase().contains(q) || it.category.lowercase().contains(q)
        }
    }
}
