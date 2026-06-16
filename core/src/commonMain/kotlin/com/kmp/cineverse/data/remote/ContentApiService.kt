package com.kmp.cineverse.data.remote

import com.kmp.cineverse.core.common.Constants
import com.kmp.cineverse.data.dto.blogs.BlogDto
import com.kmp.cineverse.data.dto.carts.CartLineDto
import com.kmp.cineverse.data.dto.jobs.JobDto
import com.kmp.cineverse.data.dto.photos.PhotoDto
import com.kmp.cineverse.data.dto.products.ProductDto
import com.kmp.cineverse.data.dto.todos.TodoDto
import com.kmp.cineverse.data.dto.users.UserDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.statement.HttpResponse
import io.ktor.http.isSuccess
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class ContentApiService(
    private val httpClient: HttpClient,
) {
    private val requestGate = Mutex()
    private val responseCache = mutableMapOf<String, Any>()

    suspend fun getUsers(): List<UserDto> = getList(Constants.USERS_ENDPOINT)

    suspend fun getTodos(): List<TodoDto> = getList(Constants.TODOS_ENDPOINT)

    suspend fun getProducts(): List<ProductDto> = getList(Constants.PRODUCTS_ENDPOINT)

    suspend fun getCarts(): List<CartLineDto> = getList(Constants.CARTS_ENDPOINT)

    suspend fun getPhotos(): List<PhotoDto> = getList(Constants.PHOTOS_ENDPOINT)

    suspend fun getJobs(): List<JobDto> = getList(Constants.JOBS_ENDPOINT)

    suspend fun getBlogs(): List<BlogDto> = getList(Constants.BLOGS_ENDPOINT)

    private suspend inline fun <reified T> getList(endpoint: String): List<T> {
        @Suppress("UNCHECKED_CAST")
        responseCache[endpoint]?.let { return it as List<T> }

        var lastError: Exception? = null
        repeat(MAX_ATTEMPTS) { attempt ->
            try {
                val result = requestGate.withLock {
                    if (attempt > 0) {
                        delay(RETRY_DELAY_MS * attempt)
                    } else {
                        delay(REQUEST_SPACING_MS)
                    }
                    fetchList<T>(endpoint)
                }
                responseCache[endpoint] = result
                return result
            } catch (e: RateLimitException) {
                lastError = e
            } catch (e: ApiException) {
                throw e
            } catch (e: Exception) {
                lastError = e
                if (attempt == MAX_ATTEMPTS - 1) throw e
            }
        }
        throw lastError ?: ApiException("Failed to load $endpoint")
    }

    private suspend inline fun <reified T> fetchList(endpoint: String): List<T> {
        val response: HttpResponse = httpClient.get("${Constants.BASE_URL}$endpoint")
        if (!response.status.isSuccess()) {
            val message = readErrorMessage(response)
            if (response.status.value == 429) {
                throw RateLimitException(message)
            }
            throw ApiException(message)
        }
        return response.body()
    }

    private suspend fun readErrorMessage(response: HttpResponse): String {
        return runCatching { response.body<ApiErrorDto>().message }
            .getOrElse { "HTTP ${response.status.value}" }
    }

    companion object {
        private const val MAX_ATTEMPTS = 4
        private const val REQUEST_SPACING_MS = 400L
        private const val RETRY_DELAY_MS = 1_200L
    }
}
