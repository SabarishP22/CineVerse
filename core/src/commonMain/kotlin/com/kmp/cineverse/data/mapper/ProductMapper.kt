package com.kmp.cineverse.data.mapper

import com.kmp.cineverse.data.dto.products.ProductDto
import com.kmp.cineverse.domain.products.Product
import kotlin.math.abs

fun ProductDto.toDomain(): Product {
    val hash = abs(id.hashCode())
    return Product(
        id = id,
        name = name,
        price = price,
        image = image,
        description = description,
        manufacturer = manufacturer,
        category = product_category?.name ?: "General",
        rating = ((hash % 30) + 20) / 10.0,
        stock = (hash % 50) + 5,
    )
}
