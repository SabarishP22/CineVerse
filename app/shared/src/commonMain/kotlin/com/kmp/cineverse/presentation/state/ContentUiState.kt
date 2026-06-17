package com.kmp.cineverse.presentation.state

import com.kmp.cineverse.domain.blogs.Blog
import com.kmp.cineverse.domain.carts.Cart
import com.kmp.cineverse.domain.carts.CartItem
import com.kmp.cineverse.domain.jobs.Job
import com.kmp.cineverse.domain.photos.Photo
import com.kmp.cineverse.domain.products.Product
import com.kmp.cineverse.domain.todos.Todo
import com.kmp.cineverse.domain.users.User

data class UserUiModel(
    val id: String,
    val fullName: String,
    val email: String,
    val phone: String,
    val company: String,
    val avatarUrl: String?,
    val addressLine: String,
)

data class TodoUiModel(
    val id: String,
    val title: String,
    val description: String,
    val completed: Boolean,
    val priority: String,
)

data class ProductUiModel(
    val id: String,
    val name: String,
    val price: Double,
    val imageUrl: String?,
    val category: String,
    val rating: Double,
    val stock: Int,
    val description: String,
    val manufacturer: String,
    val discountPercent: Int,
    val originalPrice: Double,
    val reviewCount: Int,
)

data class CartItemUiModel(
    val id: String,
    val productId: String,
    val productName: String,
    val productImageUrl: String?,
    val quantity: Int,
    val totalAmount: Double,
)

data class CartUiModel(
    val id: String,
    val orderId: Int,
    val itemCount: Int,
    val totalQuantity: Int,
    val totalAmount: Double,
    val productNames: String,
    val items: List<CartItemUiModel>,
    val primaryImageUrl: String?,
)

data class PhotoUiModel(val id: String, val caption: String, val url: String)

data class JobUiModel(
    val id: String,
    val title: String,
    val company: String,
    val location: String,
    val employmentType: String,
    val salaryRange: String,
    val salaryFrom: Int,
    val salaryTo: Int,
    val isRemote: Boolean,
    val category: String,
    val postedDate: String,
    val cardTintIndex: Int,
)

data class BlogUiModel(
    val id: String,
    val title: String,
    val subtitle: String,
    val summary: String,
    val category: String,
    val imageUrl: String?,
    val authorName: String,
    val createdAt: String,
    val readTimeMinutes: Int,
)

fun User.toUiModel() = UserUiModel(
    id = id, fullName = fullName, email = email,
    phone = contact.personal.ifBlank { contact.work },
    company = company, avatarUrl = profilePic,
    addressLine = "${address.street}, ${address.city}, ${address.country}",
)

fun Todo.toUiModel() = TodoUiModel(id, title, description, completed, priorityLevel)

fun Product.toUiModel(): ProductUiModel {
    val hash = kotlin.math.abs(id.hashCode())
    val discountPercent = (hash % 35) + 15
    val reviewCount = (hash % 400) + 50
    return ProductUiModel(
        id = id,
        name = name,
        price = price,
        imageUrl = image,
        category = category,
        rating = rating,
        stock = stock,
        description = description,
        manufacturer = manufacturer,
        discountPercent = discountPercent,
        originalPrice = price * (1 + discountPercent / 100.0),
        reviewCount = reviewCount,
    )
}

fun CartItem.toUiModel() = CartItemUiModel(
    id = id,
    productId = productId,
    productName = productName,
    productImageUrl = productImage,
    quantity = quantity,
    totalAmount = totalAmount,
)

fun Cart.toUiModel() = CartUiModel(
    id = id,
    orderId = orderId,
    itemCount = items.size,
    totalQuantity = totalQuantity,
    totalAmount = totalAmount,
    productNames = items.take(3).joinToString { it.productName },
    items = items.map { it.toUiModel() },
    primaryImageUrl = items.firstOrNull()?.productImage,
)

fun Photo.toUiModel() = PhotoUiModel(id, caption, photoUrl)

fun Job.toUiModel() = JobUiModel(
    id = id,
    title = title,
    company = company,
    location = location,
    employmentType = employmentType,
    salaryRange = "$${salaryFrom.formatSalary()} – $${salaryTo.formatSalary()}",
    salaryFrom = salaryFrom,
    salaryTo = salaryTo,
    isRemote = isRemote,
    category = category,
    postedDate = applicationDeadline.ifBlank { "Recently posted" },
    cardTintIndex = kotlin.math.abs(id.hashCode()) % 6,
)

private fun Int.formatSalary(): String =
    toString().reversed().chunked(3).joinToString(",").reversed()

fun Blog.toUiModel() = BlogUiModel(
    id, title, subtitle, summary, category, featuredImage,
    author?.name ?: "Anonymous", createdAt, readTimeMinutes,
)

fun Double.formatPrice(): String {
    val cents = kotlin.math.round(this * 100).toLong()
    val whole = cents / 100
    val fraction = (cents % 100).toInt()
    return "$$whole.${fraction.toString().padStart(2, '0')}"
}

fun Double.formatRating(): String {
    val rounded = kotlin.math.round(this * 10).toInt() / 10.0
    val whole = rounded.toInt()
    val fraction = ((rounded - whole) * 10).toInt()
    return if (fraction == 0) "$whole.0" else "$whole.$fraction"
}

sealed interface ContentListUiState<out T> {
    data object Loading : ContentListUiState<Nothing>
    data class Success<T>(val items: List<T>) : ContentListUiState<T>
    data class Error(val message: String) : ContentListUiState<Nothing>
}

sealed interface ContentDetailUiState<out T> {
    data object Loading : ContentDetailUiState<Nothing>
    data class Success<T>(val item: T) : ContentDetailUiState<T>
    data class Error(val message: String) : ContentDetailUiState<Nothing>
}
