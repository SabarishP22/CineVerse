package com.kmp.cineverse.domain.todos

data class Todo(
    val id: String,
    val title: String,
    val description: String,
    val completed: Boolean,
    val priorityLevel: String,
    val status: String,
    val dueDate: String,
)
