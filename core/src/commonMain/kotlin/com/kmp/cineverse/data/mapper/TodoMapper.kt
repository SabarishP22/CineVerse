package com.kmp.cineverse.data.mapper

import com.kmp.cineverse.data.dto.todos.TodoDto
import com.kmp.cineverse.domain.todos.Todo

fun TodoDto.toDomain(): Todo = Todo(
    id = id,
    title = name,
    description = description,
    completed = status == "completed",
    priorityLevel = priority_level,
    status = status,
    dueDate = due_date,
)
