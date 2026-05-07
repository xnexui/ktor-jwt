package com.example.security

import com.auth0.jwt.JWT
import com.auth0.jwt.JWTVerifier
import com.auth0.jwt.algorithms.Algorithm
import com.example.models.StoredUser
import java.time.Instant
import java.util.Date

class JwtTokenService(
    private val config: JwtConfig
) {
    private val algorithm: Algorithm = Algorithm.HMAC256(config.secret)

    fun generateToken(user: StoredUser): String =
        JWT.create()
            .withIssuer(config.issuer)
            .withAudience(config.audience)
            .withSubject("Authentication")
            .withClaim("userId", user.id)
            .withClaim("email", user.email)
            .withExpiresAt(Date.from(Instant.now().plusSeconds(config.expiresInSeconds)))
            .sign(algorithm)

    fun verifier(): JWTVerifier =
        JWT.require(algorithm)
            .withIssuer(config.issuer)
            .withAudience(config.audience)
            .build()
}
