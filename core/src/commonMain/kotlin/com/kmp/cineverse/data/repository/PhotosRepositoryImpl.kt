package com.kmp.cineverse.data.repository

import com.kmp.cineverse.core.common.AppResult
import com.kmp.cineverse.data.mapper.toDomain
import com.kmp.cineverse.data.remote.ContentApiService
import com.kmp.cineverse.domain.photos.Photo
import com.kmp.cineverse.domain.photos.PhotosRepository

class PhotosRepositoryImpl(
    private val apiService: ContentApiService,
) : PhotosRepository {
    private val cache = linkedMapOf<String, Photo>()

    override suspend fun getPhotos(): AppResult<List<Photo>> = try {
        if (cache.isNotEmpty()) {
            return AppResult.Success(cache.values.toList())
        }
        val photos = apiService.getPhotos().map { it.toDomain() }
        photos.forEach { cache[it.id] = it }
        if (photos.isEmpty()) AppResult.Empty else AppResult.Success(photos)
    } catch (e: Exception) {
        if (cache.isNotEmpty()) AppResult.Success(cache.values.toList())
        else AppResult.Error(e.message ?: "Failed to load photos", e)
    }

    override suspend fun getPhotoById(id: String): AppResult<Photo> {
        cache[id]?.let { return AppResult.Success(it) }
        return when (val result = getPhotos()) {
            is AppResult.Success -> cache[id]?.let { AppResult.Success(it) }
                ?: AppResult.Error("Photo not found")
            is AppResult.Error -> result
            AppResult.Empty -> AppResult.Error("Photo not found")
            AppResult.Loading -> AppResult.Error("Unexpected loading state")
        }
    }

    override fun searchPhotos(query: String): List<Photo> {
        if (query.isBlank()) return emptyList()
        val q = query.lowercase()
        return cache.values.filter { it.caption.lowercase().contains(q) }
    }
}
