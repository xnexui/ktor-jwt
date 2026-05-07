package com.example

import com.example.models.AuthResponse
import com.example.models.ErrorResponse
import com.example.models.UserResponse
import com.example.support.BaseIntegrationTest
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.server.testing.testApplication
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AuthIntegrationTest : BaseIntegrationTest() {
    @Test
    fun `register returns created auth response`() = testApplication {
        environment {
            config = testConfig()
        }

        application {
            module()
        }

        val response = client.post("/api/auth/register") {
            contentType(ContentType.Application.Json)
            setBody(
                """
                {
                  "email": "NewUser@example.com",
                  "password": "password123",
                  "fullName": "New User"
                }
                """.trimIndent()
            )
        }

        assertEquals(HttpStatusCode.Created, response.status)
        val authResponse = json.decodeFromString<AuthResponse>(response.bodyAsText())
        assertEquals("newuser@example.com", authResponse.user.email)
        assertEquals("New User", authResponse.user.fullName)
        assertTrue(authResponse.token.isNotBlank())
    }

    @Test
    fun `register duplicate user returns conflict`() = testApplication {
        environment {
            config = testConfig()
        }

        application {
            module()
        }

        client.registerUser(email = "duplicate@example.com")

        val duplicateResponse = client.post("/api/auth/register") {
            contentType(ContentType.Application.Json)
            setBody(
                """
                {
                  "email": "duplicate@example.com",
                  "password": "password123",
                  "fullName": "Duplicate User"
                }
                """.trimIndent()
            )
        }

        assertEquals(HttpStatusCode.Conflict, duplicateResponse.status)
        val error = json.decodeFromString<ErrorResponse>(duplicateResponse.bodyAsText())
        assertEquals("User with email=duplicate@example.com already exists.", error.message)
    }

    @Test
    fun `login returns token for valid credentials`() = testApplication {
        environment {
            config = testConfig()
        }

        application {
            module()
        }

        client.registerUser(email = "login@example.com", password = "password123", fullName = "Login User")

        val response = client.post("/api/auth/login") {
            contentType(ContentType.Application.Json)
            setBody(
                """
                {
                  "email": "login@example.com",
                  "password": "password123"
                }
                """.trimIndent()
            )
        }

        assertEquals(HttpStatusCode.OK, response.status)
        val authResponse = json.decodeFromString<AuthResponse>(response.bodyAsText())
        assertEquals("login@example.com", authResponse.user.email)
        assertTrue(authResponse.token.isNotBlank())
    }

    @Test
    fun `login with wrong password returns unauthorized`() = testApplication {
        environment {
            config = testConfig()
        }

        application {
            module()
        }

        client.registerUser(email = "wrongpass@example.com", password = "password123", fullName = "Wrong Pass")

        val response = client.post("/api/auth/login") {
            contentType(ContentType.Application.Json)
            setBody(
                """
                {
                  "email": "wrongpass@example.com",
                  "password": "incorrect-password"
                }
                """.trimIndent()
            )
        }

        assertEquals(HttpStatusCode.Unauthorized, response.status)
        val error = json.decodeFromString<ErrorResponse>(response.bodyAsText())
        assertEquals("Invalid email or password.", error.message)
    }

    @Test
    fun `protected endpoint without token returns unauthorized`() = testApplication {
        environment {
            config = testConfig()
        }

        application {
            module()
        }

        val response = client.get("/api/auth/me")

        assertEquals(HttpStatusCode.Unauthorized, response.status)
        val error = json.decodeFromString<ErrorResponse>(response.bodyAsText())
        assertEquals("Token is missing or invalid.", error.message)
    }

    @Test
    fun `protected endpoint with token returns current user`() = testApplication {
        environment {
            config = testConfig()
        }

        application {
            module()
        }

        val authResponse = client.registerUser(
            email = "current@example.com",
            password = "password123",
            fullName = "Current User"
        )

        val response = client.get("/api/auth/me") {
            header(HttpHeaders.Authorization, "Bearer ${authResponse.token}")
        }

        assertEquals(HttpStatusCode.OK, response.status)
        val currentUser = json.decodeFromString<UserResponse>(response.bodyAsText())
        assertEquals("current@example.com", currentUser.email)
        assertEquals("Current User", currentUser.fullName)
    }
}
