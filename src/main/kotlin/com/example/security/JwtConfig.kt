package com.example.security

import io.ktor.server.config.ApplicationConfig

data class JwtConfig(
    val secret: String,
    val issuer: String,
    val audience: String,
    val realm: String,
    val expiresInSeconds: Long
)

fun ApplicationConfig.toJwtConfig(): JwtConfig =
    JwtConfig(
        secret = property("jwt.secret").getString(),
        issuer = property("jwt.issuer").getString(),
        audience = property("jwt.audience").getString(),
        realm = property("jwt.realm").getString(),
        expiresInSeconds = property("jwt.expiresInSeconds").getString().toLong()
    )
