package com.kmp.cineverse.data.remote

import com.kmp.cineverse.core.common.Constants
import com.kmp.cineverse.data.dto.MovieResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

class MovieApiService(
    private val httpClient: HttpClient,
) {
    suspend fun getMovies(page: Int): MovieResponseDto {
        return httpClient.get("${Constants.BASE_URL}${Constants.MOVIES_ENDPOINT}") {
            parameter("page", page)
        }.body()
    }
}
