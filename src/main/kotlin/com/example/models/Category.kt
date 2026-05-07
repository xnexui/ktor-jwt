package com.example.models

import com.example.validation.ValidationException
import kotlinx.serialization.Serializable

@Serializable
data class Category(
    val id: Int,
    val name: String,
    val description: String? = null
)

@Serializable
data class CategoryRequest(
    val name: String,
    val description: String? = null
)

fun CategoryRequest.validate() {
    if (name.isBlank()) {
        throw ValidationException("Category name must not be blank.")
    }
    if (name.length > 100) {
        throw ValidationException("Category name must be at most 100 characters.")
    }
    if (description != null && description.length > 255) {
        throw ValidationException("Category description must be at most 255 characters.")
    }
}
