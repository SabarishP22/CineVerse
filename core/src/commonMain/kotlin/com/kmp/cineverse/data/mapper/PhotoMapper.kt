package com.kmp.cineverse.data.mapper

import com.kmp.cineverse.data.dto.photos.PhotoDto
import com.kmp.cineverse.domain.photos.Photo

fun PhotoDto.toDomain(): Photo = Photo(
    id = id,
    caption = caption,
    photoUrl = photo_url,
)
