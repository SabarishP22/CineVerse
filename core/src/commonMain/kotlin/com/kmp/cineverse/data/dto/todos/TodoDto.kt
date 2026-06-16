package com.kmp.cineverse.data.dto.todos

import kotlinx.serialization.Serializable

@Serializable
data class TodoDto(
    val id: String,
    val name: String = "",
    val description: String = "",
    val due_date: String = "",
    val priority_level: String = "",
    val status: String = "",
)
