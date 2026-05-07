package com.example.database

import io.ktor.server.config.ApplicationConfig

data class DatabaseConfig(
    val driverClassName: String,
    val jdbcUrl: String,
    val username: String,
    val password: String,
    val maximumPoolSize: Int
)

fun ApplicationConfig.toDatabaseConfig(): DatabaseConfig =
    DatabaseConfig(
        driverClassName = property("database.driverClassName").getString(),
        jdbcUrl = property("database.jdbcUrl").getString(),
        username = property("database.username").getString(),
        password = property("database.password").getString(),
        maximumPoolSize = property("database.maximumPoolSize").getString().toInt()
    )
