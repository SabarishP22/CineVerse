package com.kmp.cineverse.data.remote

import com.kmp.cineverse.core.common.Constants
import com.kmp.cineverse.data.dto.blogs.BlogDto
import com.kmp.cineverse.data.dto.carts.CartLineDto
import com.kmp.cineverse.data.dto.games.GamesResponseDto
import com.kmp.cineverse.data.dto.jobs.JobDto
import com.kmp.cineverse.data.dto.photos.PhotoDto
import com.kmp.cineverse.data.dto.products.ProductDto
import com.kmp.cineverse.data.dto.todos.TodoDto
import com.kmp.cineverse.data.dto.users.UserDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

class ContentApiService(
    private val httpClient: HttpClient,
) {
    suspend fun getUsers(): List<UserDto> =
        httpClient.get("${Constants.BASE_URL}${Constants.USERS_ENDPOINT}").body()

    suspend fun getTodos(): List<TodoDto> =
        httpClient.get("${Constants.BASE_URL}${Constants.TODOS_ENDPOINT}").body()

    suspend fun getProducts(): List<ProductDto> =
        httpClient.get("${Constants.BASE_URL}${Constants.PRODUCTS_ENDPOINT}").body()

    suspend fun getCarts(): List<CartLineDto> =
        httpClient.get("${Constants.BASE_URL}${Constants.CARTS_ENDPOINT}").body()

    suspend fun getPhotos(): List<PhotoDto> =
        httpClient.get("${Constants.BASE_URL}${Constants.PHOTOS_ENDPOINT}").body()

    suspend fun getJobs(): List<JobDto> =
        httpClient.get("${Constants.BASE_URL}${Constants.JOBS_ENDPOINT}").body()

    suspend fun getGames(cursor: String? = null): GamesResponseDto =
        httpClient.get("${Constants.BASE_URL}${Constants.GAMES_ENDPOINT}") {
            if (!cursor.isNullOrBlank()) parameter("cursor", cursor)
        }.body()

    suspend fun getBlogs(): List<BlogDto> =
        httpClient.get("${Constants.BASE_URL}${Constants.BLOGS_ENDPOINT}").body()
}
