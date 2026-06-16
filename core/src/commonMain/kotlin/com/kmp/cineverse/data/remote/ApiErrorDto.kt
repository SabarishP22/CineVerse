package com.kmp.cineverse.data.remote

import kotlinx.serialization.Serializable

@Serializable
internal data class ApiErrorDto(
    val message: String = "Request failed",
)

internal class ApiException(message: String, cause: Throwable? = null) : Exception(message, cause)

internal class RateLimitException(message: String) : Exception(message)
