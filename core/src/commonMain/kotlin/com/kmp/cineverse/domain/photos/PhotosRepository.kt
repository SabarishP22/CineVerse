package com.kmp.cineverse.domain.photos

import com.kmp.cineverse.core.common.AppResult

interface PhotosRepository {
    suspend fun getPhotos(): AppResult<List<Photo>>
    suspend fun getPhotoById(id: String): AppResult<Photo>
    fun searchPhotos(query: String): List<Photo>
}
