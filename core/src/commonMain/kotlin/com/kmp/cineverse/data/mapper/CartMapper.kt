package com.kmp.cineverse.data.mapper

import com.kmp.cineverse.data.dto.carts.CartLineDto
import com.kmp.cineverse.domain.carts.Cart
import com.kmp.cineverse.domain.carts.CartItem

fun List<CartLineDto>.toCarts(): List<Cart> {
    return groupBy { it.order_id }
        .map { (orderId, lines) ->
            val items = lines.map { line ->
                CartItem(
                    id = line.id,
                    productId = line.product_id,
                    productName = line.product?.name ?: "Product",
                    productImage = line.product?.image,
                    quantity = line.quantity,
                    unitPrice = line.product?.price ?: 0.0,
                    totalAmount = line.total_amount.toDoubleOrNull() ?: 0.0,
                )
            }
            Cart(
                id = orderId.toString(),
                orderId = orderId,
                items = items,
                totalQuantity = items.sumOf { it.quantity },
                totalAmount = items.sumOf { it.totalAmount },
            )
        }
        .sortedByDescending { it.orderId }
}
