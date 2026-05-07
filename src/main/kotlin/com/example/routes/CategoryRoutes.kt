package com.example.routes

import com.example.plugins.AUTH_JWT
import com.example.service.CategoryService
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

fun Route.categoryRoutes(categoryService: CategoryService) {
    route("/categories") {
        get {
            call.respond(categoryService.getAll())
        }

        get("/{id}") {
            val id = call.requirePositiveId()
            call.respond(categoryService.getById(id))
        }

        get("/{id}/tasks") {
            val id = call.requirePositiveId()
            call.respond(categoryService.getTasks(id))
        }

        authenticate(AUTH_JWT) {
            post {
                call.requireAuthenticatedUser()
                val request = call.receiveCategoryRequest()
                val createdCategory = categoryService.create(request)
                call.response.header(HttpHeaders.Location, "/api/categories/${createdCategory.id}")
                call.respond(HttpStatusCode.Created, createdCategory)
            }

            put("/{id}") {
                call.requireAuthenticatedUser()
                val id = call.requirePositiveId()
                val request = call.receiveCategoryRequest()
                val updatedCategory = categoryService.update(id, request)
                call.respond(updatedCategory)
            }

            delete("/{id}") {
                call.requireAuthenticatedUser()
                val id = call.requirePositiveId()
                categoryService.delete(id)
                call.respond(HttpStatusCode.NoContent)
            }
        }
    }
}
