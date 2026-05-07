package com.example.plugins

import com.example.models.ErrorResponse
import com.example.validation.ConflictException
import com.example.validation.NotFoundException
import com.example.validation.UnauthorizedException
import com.example.validation.ValidationException
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.plugins.statuspages.exception
import io.ktor.server.response.respond
import org.jetbrains.exposed.exceptions.ExposedSQLException
import java.sql.SQLException

fun Application.configureStatusPages() {
    install(StatusPages) {
        exception<ValidationException> { call, cause ->
            call.respond(HttpStatusCode.BadRequest, ErrorResponse(cause.message ?: "Validation error."))
        }

        exception<NotFoundException> { call, cause ->
            call.respond(HttpStatusCode.NotFound, ErrorResponse(cause.message ?: "Resource not found."))
        }

        exception<ConflictException> { call, cause ->
            call.respond(HttpStatusCode.Conflict, ErrorResponse(cause.message ?: "Request conflict."))
        }

        exception<UnauthorizedException> { call, cause ->
            call.respond(HttpStatusCode.Unauthorized, ErrorResponse(cause.message ?: "Unauthorized."))
        }

        exception<ExposedSQLException> { call, cause ->
            val (status, message) = cause.toDatabaseResponse()
            if (status == HttpStatusCode.InternalServerError) {
                this@configureStatusPages.environment.log.error("Unhandled database error", cause)
            } else {
                this@configureStatusPages.environment.log.warn("Database constraint violation: {}", message)
            }

            call.respond(status, ErrorResponse(message))
        }

        exception<SQLException> { call, cause ->
            val (status, message) = cause.toDatabaseResponse()
            if (status == HttpStatusCode.InternalServerError) {
                this@configureStatusPages.environment.log.error("Unhandled SQL error", cause)
            } else {
                this@configureStatusPages.environment.log.warn("SQL constraint violation: {}", message)
            }

            call.respond(status, ErrorResponse(message))
        }

        exception<Throwable> { call, cause ->
            this@configureStatusPages.environment.log.error("Unhandled server error", cause)
            call.respond(
                HttpStatusCode.InternalServerError,
                ErrorResponse("Internal server error.")
            )
        }
    }
}

private fun Throwable.toDatabaseResponse(): Pair<HttpStatusCode, String> {
    val sqlState = (this as? SQLException)?.sqlState ?: (cause as? SQLException)?.sqlState

    return when (sqlState) {
        "23505" -> HttpStatusCode.Conflict to "The request conflicts with an existing record."
        "23503" -> HttpStatusCode.Conflict to "The request violates a relationship constraint."
        "23502" -> HttpStatusCode.BadRequest to "The request violates a required field constraint."
        else -> HttpStatusCode.InternalServerError to "Database error."
    }
}
