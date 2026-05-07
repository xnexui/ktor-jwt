package com.example.plugins

import com.example.database.DatabaseFactory
import com.example.database.toDatabaseConfig
import io.ktor.server.application.Application
import io.ktor.server.application.ApplicationStopped

fun Application.configureDatabases() {
    DatabaseFactory.init(environment.config.toDatabaseConfig())
    environment.monitor.subscribe(ApplicationStopped) {
        DatabaseFactory.close()
    }
}
