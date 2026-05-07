package com.example.plugins

import com.example.models.ErrorResponse
import com.example.security.JwtConfig
import com.example.security.JwtTokenService
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.auth.Authentication
import io.ktor.server.auth.jwt.jwt
import io.ktor.server.response.respond

const val AUTH_JWT = "auth-jwt"

fun Application.configureSecurity(jwtConfig: JwtConfig) {
    val tokenService = JwtTokenService(jwtConfig)

    install(Authentication) {
        jwt(AUTH_JWT) {
            realm = jwtConfig.realm
            verifier(tokenService.verifier())
            validate { credential ->
                val userId = credential.payload.getClaim("userId").asInt()
                val email = credential.payload.getClaim("email").asString()
                if (userId != null && !email.isNullOrBlank()) {
                    io.ktor.server.auth.jwt.JWTPrincipal(credential.payload)
                } else {
                    null
                }
            }
            challenge { _, _ ->
                call.respond(HttpStatusCode.Unauthorized, ErrorResponse("Token is missing or invalid."))
            }
        }
    }
}
