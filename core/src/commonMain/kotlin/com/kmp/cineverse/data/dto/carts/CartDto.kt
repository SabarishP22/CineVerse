package com.kmp.cineverse.data.dto.carts

import com.kmp.cineverse.data.dto.products.ProductDto
import kotlinx.serialization.Serializable

@Serializable
data class CartLineDto(
    val id: String,
    val order_id: Int = 0,
    val product_id: String = "",
    val quantity: Int = 0,
    val total_amount: String = "0",
    val product: ProductDto? = null,
)
