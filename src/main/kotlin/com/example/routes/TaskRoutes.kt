package com.example.routes

import com.example.plugins.AUTH_JWT
import com.example.service.TaskService
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.call
import io.ktor.server.auth.authenticate
import io.ktor.server.response.header
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.route

fun Route.taskRoutes(taskService: TaskService) {
    route("/tasks") {
        get {
            val categoryId = call.optionalPositiveQueryParameter("categoryId")
            call.respond(taskService.getAll(categoryId))
        }

        get("/{id}") {
            val id = call.requirePositiveId()
            call.respond(taskService.getById(id))
        }

        authenticate(AUTH_JWT) {
            post {
                call.requireAuthenticatedUser()
                val request = call.receiveTaskRequest()
                val createdTask = taskService.create(request)
                call.response.header(HttpHeaders.Location, "/api/tasks/${createdTask.id}")
                call.respond(HttpStatusCode.Created, createdTask)
            }

            put("/{id}") {
                call.requireAuthenticatedUser()
                val id = call.requirePositiveId()
                val request = call.receiveTaskRequest()
                val updatedTask = taskService.update(id, request)
                call.respond(updatedTask)
            }

            delete("/{id}") {
                call.requireAuthenticatedUser()
                val id = call.requirePositiveId()
                taskService.delete(id)
                call.respond(HttpStatusCode.NoContent)
            }
        }
    }
}
