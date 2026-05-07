package com.example.support

import com.example.database.DatabaseFactory
import com.example.models.AuthResponse
import com.example.models.StoredUser
import com.example.security.JwtConfig
import com.example.security.JwtTokenService
import io.ktor.client.HttpClient
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.server.config.MapApplicationConfig
import java.util.UUID
import kotlinx.serialization.json.Json
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach

private const val defaultPassword = "password123"

val testJwtConfig = JwtConfig(
    secret = "test-secret-which-is-long-enough",
    issuer = "ktor-jwt-backend-test",
    audience = "ktor-jwt-backend-test-audience",
    realm = "Test API",
    expiresInSeconds = 3_600
)

fun createInMemoryDbUrl(): String =
    "jdbc:h2:mem:${UUID.randomUUID()};MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1"

fun createTestApplicationConfig(dbUrl: String) = MapApplicationConfig(
    "database.driverClassName" to "org.h2.Driver",
    "database.jdbcUrl" to dbUrl,
    "database.username" to "sa",
    "database.password" to "",
    "database.maximumPoolSize" to "4",
    "jwt.secret" to testJwtConfig.secret,
    "jwt.issuer" to testJwtConfig.issuer,
    "jwt.audience" to testJwtConfig.audience,
    "jwt.realm" to testJwtConfig.realm,
    "jwt.expiresInSeconds" to testJwtConfig.expiresInSeconds.toString()
)

fun createTestToken(
    userId: Int = 1,
    email: String = "tester@example.com",
    fullName: String = "Test User"
): String =
    JwtTokenService(testJwtConfig).generateToken(
        StoredUser(
            id = userId,
            email = email,
            fullName = fullName,
            passwordHash = "ignored"
        )
    )

abstract class BaseIntegrationTest {
    protected val json = Json { ignoreUnknownKeys = true }
    protected lateinit var dbUrl: String

    @BeforeEach
    fun baseSetUp() {
        dbUrl = createInMemoryDbUrl()
    }

    @AfterEach
    fun baseTearDown() {
        DatabaseFactory.close()
    }

    protected fun testConfig() = createTestApplicationConfig(dbUrl)

    protected suspend fun HttpClient.registerUser(
        email: String = "user@example.com",
        password: String = defaultPassword,
        fullName: String = "API User"
    ): AuthResponse {
        val response = post("/api/auth/register") {
            contentType(ContentType.Application.Json)
            setBody(
                """
                {
                  "email": "$email",
                  "password": "$password",
                  "fullName": "$fullName"
                }
                """.trimIndent()
            )
        }

        return json.decodeFromString(response.bodyAsText())
    }
}
