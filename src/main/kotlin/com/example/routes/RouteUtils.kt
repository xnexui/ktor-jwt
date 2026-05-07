package com.example.routes

import com.example.models.AuthenticatedUser
import com.example.models.CategoryRequest
import com.example.models.LoginRequest
import com.example.models.RegisterRequest
import com.example.models.TaskRequest
import com.example.models.validate
import com.example.validation.UnauthorizedException
import com.example.validation.ValidationException
import io.ktor.server.application.ApplicationCall
import io.ktor.server.auth.jwt.JWTPrincipal
import io.ktor.server.auth.principal
import io.ktor.server.plugins.ContentTransformationException
import io.ktor.server.request.receive

private const val INVALID_BODY_MESSAGE =
    "Request body is missing required fields, has invalid types, or contains malformed JSON."

suspend fun ApplicationCall.receiveCategoryRequest(): CategoryRequest =
    receiveValidatedRequest {
        validate()
    }

suspend fun ApplicationCall.receiveTaskRequest(): TaskRequest =
    receiveValidatedRequest {
        validate()
    }

suspend fun ApplicationCall.receiveRegisterRequest(): RegisterRequest =
    receiveValidatedRequest {
        validate()
    }

suspend fun ApplicationCall.receiveLoginRequest(): LoginRequest =
    receiveValidatedRequest {
        validate()
    }

fun ApplicationCall.requireAuthenticatedUser(): AuthenticatedUser {
    val principal = principal<JWTPrincipal>()
        ?: throw UnauthorizedException("Token is missing or invalid.")
    val userId = principal.payload.getClaim("userId").asInt()
        ?: throw UnauthorizedException("Token is missing or invalid.")
    val email = principal.payload.getClaim("email").asString()
        ?: throw UnauthorizedException("Token is missing or invalid.")

    return AuthenticatedUser(id = userId, email = email)
}

private suspend inline fun <reified T : Any> ApplicationCall.receiveValidatedRequest(
    validator: T.() -> Unit
): T {
    val request = try {
        receive<T>()
    } catch (_: ContentTransformationException) {
        throw ValidationException(INVALID_BODY_MESSAGE)
    }

    request.validator()
    return request
}

fun ApplicationCall.requirePositiveId(parameterName: String = "id"): Int {
    val id = parameters[parameterName]?.toIntOrNull()
        ?: throw ValidationException("Path parameter '$parameterName' must be a valid integer.")

    if (id <= 0) {
        throw ValidationException("Path parameter '$parameterName' must be greater than 0.")
    }

    return id
}

fun ApplicationCall.optionalPositiveQueryParameter(parameterName: String): Int? {
    val rawValue = request.queryParameters[parameterName] ?: return null
    val value = rawValue.toIntOrNull()
        ?: throw ValidationException("Query parameter '$parameterName' must be a valid integer.")

    if (value <= 0) {
        throw ValidationException("Query parameter '$parameterName' must be greater than 0.")
    }

    return value
}
