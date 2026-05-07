package com.example.plugins

import com.example.routes.authRoutes
import com.example.routes.categoryRoutes
import com.example.routes.taskRoutes
import com.example.service.AuthService
import com.example.service.CategoryService
import com.example.service.TaskService
import io.ktor.server.application.Application
import io.ktor.server.routing.route
import io.ktor.server.routing.routing

fun Application.configureRouting(
    authService: AuthService,
    categoryService: CategoryService,
    taskService: TaskService
) {
    routing {
        route("/api") {
            authRoutes(authService)
            categoryRoutes(categoryService)
            taskRoutes(taskService)
        }
    }
}
