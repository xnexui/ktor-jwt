package com.example.routes

import com.example.plugins.AUTH_JWT
import com.example.service.AuthService
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.call
import io.ktor.server.auth.authenticate
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route

fun Route.authRoutes(authService: AuthService) {
    route("/auth") {
        post("/register") {
            val request = call.receiveRegisterRequest()
            val authResponse = authService.register(request)
            call.respond(HttpStatusCode.Created, authResponse)
        }

        post("/login") {
            val request = call.receiveLoginRequest()
            call.respond(authService.login(request))
        }

        authenticate(AUTH_JWT) {
            get("/me") {
                val user = call.requireAuthenticatedUser()
                call.respond(authService.getProfile(user.id))
            }
        }
    }
}
