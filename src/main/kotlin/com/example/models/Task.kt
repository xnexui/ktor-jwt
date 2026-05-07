package com.example.models

import com.example.validation.ValidationException
import kotlinx.serialization.Serializable

@Serializable
data class Task(
    val id: Int,
    val title: String,
    val description: String? = null,
    val completed: Boolean,
    val categoryId: Int
)

@Serializable
data class TaskRequest(
    val title: String,
    val description: String? = null,
    val completed: Boolean = false,
    val categoryId: Int
)

fun TaskRequest.validate() {
    if (title.isBlank()) {
        throw ValidationException("Task title must not be blank.")
    }
    if (title.length > 150) {
        throw ValidationException("Task title must be at most 150 characters.")
    }
    if (description != null && description.length > 3_000) {
        throw ValidationException("Task description must be at most 3000 characters.")
    }
    if (categoryId <= 0) {
        throw ValidationException("Task categoryId must be greater than 0.")
    }
}
