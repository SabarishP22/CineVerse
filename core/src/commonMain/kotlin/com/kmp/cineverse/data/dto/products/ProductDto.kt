package com.kmp.cineverse.data.dto.products

import kotlinx.serialization.Serializable

@Serializable
data class ProductDto(
    val id: String,
    val name: String = "",
    val price: Double = 0.0,
    val image: String? = null,
    val description: String = "",
    val manufacturer: String = "",
    val product_category: ProductCategoryDto? = null,
)

@Serializable
data class ProductCategoryDto(
    val id: String = "",
    val name: String = "",
)
