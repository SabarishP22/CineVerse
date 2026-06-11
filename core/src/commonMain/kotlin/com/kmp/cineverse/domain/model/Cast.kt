package com.kmp.cineverse.domain.model

data class Cast(
    val id: String,
    val name: String,
    val character: String,
    val profilePath: String?,
    val popularity: Double,
)
