package com.kmp.cineverse.domain.products

data class Product(
    val id: String,
    val name: String,
    val price: Double,
    val image: String?,
    val description: String,
    val manufacturer: String,
    val category: String,
    val rating: Double,
    val stock: Int,
)
