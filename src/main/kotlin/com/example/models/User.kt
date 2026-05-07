package com.example.models

import com.example.validation.ValidationException
import kotlinx.serialization.Serializable

private val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")

@Serializable
data class UserResponse(
    val id: Int,
    val email: String,
    val fullName: String
)

data class StoredUser(
    val id: Int,
    val email: String,
    val fullName: String,
    val passwordHash: String
) {
    fun toResponse(): UserResponse = UserResponse(
        id = id,
        email = email,
        fullName = fullName
    )
}

data class AuthenticatedUser(
    val id: Int,
    val email: String
)

@Serializable
data class RegisterRequest(
    val email: String,
    val password: String,
    val fullName: String
)

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class AuthResponse(
    val token: String,
    val user: UserResponse
)

fun RegisterRequest.validate() {
    validateEmail(email)
    if (password.length < 8) {
        throw ValidationException("Password must contain at least 8 characters.")
    }
    if (fullName.isBlank()) {
        throw ValidationException("Full name must not be blank.")
    }
    if (fullName.length > 100) {
        throw ValidationException("Full name must be at most 100 characters.")
    }
}

fun LoginRequest.validate() {
    validateEmail(email)
    if (password.isBlank()) {
        throw ValidationException("Password must not be blank.")
    }
}

private fun validateEmail(email: String) {
    if (email.isBlank()) {
        throw ValidationException("Email must not be blank.")
    }
    if (!emailRegex.matches(email.trim())) {
        throw ValidationException("Email must be a valid email address.")
    }
}
