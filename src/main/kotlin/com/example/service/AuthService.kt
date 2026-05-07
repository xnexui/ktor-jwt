package com.example.service

import com.example.models.AuthResponse
import com.example.models.LoginRequest
import com.example.models.RegisterRequest
import com.example.models.StoredUser
import com.example.models.UserResponse
import com.example.repository.UserRepository
import com.example.security.JwtTokenService
import com.example.validation.ConflictException
import com.example.validation.NotFoundException
import com.example.validation.UnauthorizedException
import org.mindrot.jbcrypt.BCrypt

interface AuthService {
    suspend fun register(request: RegisterRequest): AuthResponse
    suspend fun login(request: LoginRequest): AuthResponse
    suspend fun getProfile(userId: Int): UserResponse
}

class DefaultAuthService(
    private val userRepository: UserRepository,
    private val tokenService: JwtTokenService
) : AuthService {
    override suspend fun register(request: RegisterRequest): AuthResponse {
        val normalizedEmail = request.email.trim().lowercase()
        if (userRepository.getByEmail(normalizedEmail) != null) {
            throw ConflictException("User with email=$normalizedEmail already exists.")
        }

        val fullName = request.fullName.trim()
        val passwordHash = BCrypt.hashpw(request.password, BCrypt.gensalt())
        val user = userRepository.create(
            email = normalizedEmail,
            fullName = fullName,
            passwordHash = passwordHash
        )

        return user.toAuthResponse()
    }

    override suspend fun login(request: LoginRequest): AuthResponse {
        val normalizedEmail = request.email.trim().lowercase()
        val user = userRepository.getByEmail(normalizedEmail)
            ?: throw UnauthorizedException("Invalid email or password.")

        if (!BCrypt.checkpw(request.password, user.passwordHash)) {
            throw UnauthorizedException("Invalid email or password.")
        }

        return user.toAuthResponse()
    }

    override suspend fun getProfile(userId: Int): UserResponse {
        val user = userRepository.getById(userId)
            ?: throw NotFoundException("User with id=$userId was not found.")

        return user.toResponse()
    }

    private fun StoredUser.toAuthResponse(): AuthResponse =
        AuthResponse(
            token = tokenService.generateToken(this),
            user = toResponse()
        )
}
