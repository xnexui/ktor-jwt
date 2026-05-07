package com.example

import com.example.plugins.configureCors
import com.example.plugins.configureDatabases
import com.example.plugins.configureMonitoring
import com.example.plugins.configureRouting
import com.example.plugins.configureSecurity
import com.example.plugins.configureSerialization
import com.example.plugins.configureStatusPages
import com.example.repository.ExposedCategoryRepository
import com.example.repository.ExposedTaskRepository
import com.example.repository.ExposedUserRepository
import com.example.security.JwtTokenService
import com.example.security.toJwtConfig
import com.example.service.AuthService
import com.example.service.CategoryService
import com.example.service.DefaultAuthService
import com.example.service.DefaultCategoryService
import com.example.service.DefaultTaskService
import com.example.service.TaskService
import io.ktor.server.application.Application

fun Application.module() {
    configureDatabases()
    configureMonitoring()
    configureCors()
    configureSerialization()
    configureStatusPages()
    val jwtConfig = environment.config.toJwtConfig()
    configureSecurity(jwtConfig)

    val categoryRepository = ExposedCategoryRepository()
    val taskRepository = ExposedTaskRepository()
    val userRepository = ExposedUserRepository()
    val tokenService = JwtTokenService(jwtConfig)

    val categoryService: CategoryService = DefaultCategoryService(categoryRepository, taskRepository)
    val taskService: TaskService = DefaultTaskService(taskRepository, categoryRepository)
    val authService: AuthService = DefaultAuthService(userRepository, tokenService)

    configureRouting(authService, categoryService, taskService)
}
