package com.example

import com.example.models.ErrorResponse
import com.example.models.Task
import com.example.support.BaseIntegrationTest
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.put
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

class TaskManagerIntegrationTest : BaseIntegrationTest() {
    @Test
    fun `seed data and related endpoints work`() = testApplication {
        environment {
            config = testConfig()
        }

        application {
            module()
        }

        val categoryTasksResponse = client.get("/api/categories/1/tasks")
        assertEquals(HttpStatusCode.OK, categoryTasksResponse.status)
        val categoryTasks = json.decodeFromString<List<Task>>(categoryTasksResponse.bodyAsText())
        assertEquals(2, categoryTasks.size)

        val filteredTasksResponse = client.get("/api/tasks?categoryId=1")
        assertEquals(HttpStatusCode.OK, filteredTasksResponse.status)
        val filteredTasks = json.decodeFromString<List<Task>>(filteredTasksResponse.bodyAsText())
        assertEquals(categoryTasks, filteredTasks)
    }

    @Test
    fun `authenticated task creation persists to database`() = testApplication {
        environment {
            config = testConfig()
        }

        application {
            module()
        }

        val authResponse = client.registerUser(email = "creator@example.com")

        val createResponse = client.post("/api/tasks") {
            header(HttpHeaders.Authorization, "Bearer ${authResponse.token}")
            contentType(ContentType.Application.Json)
            setBody(
                """
                {
                  "title": "Ship JWT backend",
                  "description": "Finish secure endpoints and tests.",
                  "completed": false,
                  "categoryId": 1
                }
                """.trimIndent()
            )
        }

        assertEquals(HttpStatusCode.Created, createResponse.status)
        val createdTask = json.decodeFromString<Task>(createResponse.bodyAsText())
        assertEquals("Ship JWT backend", createdTask.title)

        val persistedResponse = client.get("/api/tasks/${createdTask.id}")
        assertEquals(HttpStatusCode.OK, persistedResponse.status)
        val persistedTask = json.decodeFromString<Task>(persistedResponse.bodyAsText())
        assertEquals(createdTask, persistedTask)
    }

    @Test
    fun `authenticated task update persists to database`() = testApplication {
        environment {
            config = testConfig()
        }

        application {
            module()
        }

        val authResponse = client.registerUser(email = "updater@example.com")

        val createdTask = json.decodeFromString<Task>(
            client.post("/api/tasks") {
                header(HttpHeaders.Authorization, "Bearer ${authResponse.token}")
                contentType(ContentType.Application.Json)
                setBody(
                    """
                    {
                      "title": "Before update",
                      "description": "Original value.",
                      "completed": false,
                      "categoryId": 1
                    }
                    """.trimIndent()
                )
            }.bodyAsText()
        )

        val updateResponse = client.put("/api/tasks/${createdTask.id}") {
            header(HttpHeaders.Authorization, "Bearer ${authResponse.token}")
            contentType(ContentType.Application.Json)
            setBody(
                """
                {
                  "title": "After update",
                  "description": "Updated value.",
                  "completed": true,
                  "categoryId": 1
                }
                """.trimIndent()
            )
        }

        assertEquals(HttpStatusCode.OK, updateResponse.status)
        val updatedTask = json.decodeFromString<Task>(updateResponse.bodyAsText())
        assertEquals("After update", updatedTask.title)
        assertTrue(updatedTask.completed)
    }

    @Test
    fun `authenticated task delete removes record`() = testApplication {
        environment {
            config = testConfig()
        }

        application {
            module()
        }

        val authResponse = client.registerUser(email = "deleter@example.com")

        val createdTask = json.decodeFromString<Task>(
            client.post("/api/tasks") {
                header(HttpHeaders.Authorization, "Bearer ${authResponse.token}")
                contentType(ContentType.Application.Json)
                setBody(
                    """
                    {
                      "title": "Delete me",
                      "description": "Disposable task.",
                      "completed": false,
                      "categoryId": 1
                    }
                    """.trimIndent()
                )
            }.bodyAsText()
        )

        val deleteResponse = client.delete("/api/tasks/${createdTask.id}") {
            header(HttpHeaders.Authorization, "Bearer ${authResponse.token}")
        }

        assertEquals(HttpStatusCode.NoContent, deleteResponse.status)

        val getResponse = client.get("/api/tasks/${createdTask.id}")
        assertEquals(HttpStatusCode.NotFound, getResponse.status)
    }

    @Test
    fun `creating task for missing category returns not found`() = testApplication {
        environment {
            config = testConfig()
        }

        application {
            module()
        }

        val authResponse = client.registerUser(email = "missing-category@example.com")

        val response = client.post("/api/tasks") {
            header(HttpHeaders.Authorization, "Bearer ${authResponse.token}")
            contentType(ContentType.Application.Json)
            setBody(
                """
                {
                  "title": "Broken task",
                  "description": "Category does not exist.",
                  "completed": false,
                  "categoryId": 999
                }
                """.trimIndent()
            )
        }

        assertEquals(HttpStatusCode.NotFound, response.status)
        val error = json.decodeFromString<ErrorResponse>(response.bodyAsText())
        assertEquals("Category with id=999 was not found.", error.message)
    }

    @Test
    fun `deleting category with children returns conflict`() = testApplication {
        environment {
            config = testConfig()
        }

        application {
            module()
        }

        val authResponse = client.registerUser(email = "category-owner@example.com")

        val response = client.delete("/api/categories/1") {
            header(HttpHeaders.Authorization, "Bearer ${authResponse.token}")
        }

        assertEquals(HttpStatusCode.Conflict, response.status)
        val error = json.decodeFromString<ErrorResponse>(response.bodyAsText())
        assertEquals("The request violates a relationship constraint.", error.message)
    }
}
