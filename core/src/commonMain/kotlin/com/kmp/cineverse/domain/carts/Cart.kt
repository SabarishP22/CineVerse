package com.kmp.cineverse.domain.carts

data class CartItem(
    val id: String,
    val productId: String,
    val productName: String,
    val productImage: String?,
    val quantity: Int,
    val unitPrice: Double,
    val totalAmount: Double,
)

data class Cart(
    val id: String,
    val orderId: Int,
    val items: List<CartItem>,
    val totalQuantity: Int,
    val totalAmount: Double,
)
