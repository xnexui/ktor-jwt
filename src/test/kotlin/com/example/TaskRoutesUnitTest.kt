package com.example

import com.example.models.ErrorResponse
import com.example.models.Task
import com.example.models.TaskRequest
import com.example.plugins.configureSecurity
import com.example.plugins.configureSerialization
import com.example.plugins.configureStatusPages
import com.example.routes.taskRoutes
import com.example.service.TaskService
import com.example.support.createInMemoryDbUrl
import com.example.support.createTestApplicationConfig
import com.example.support.createTestToken
import com.example.support.testJwtConfig
import com.example.validation.NotFoundException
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
import io.ktor.server.routing.route
import io.ktor.server.routing.routing
import io.ktor.server.testing.testApplication
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals

class TaskRoutesUnitTest {
    private val json = Json { ignoreUnknownKeys = true }
    private val bearerToken = "Bearer ${createTestToken()}"

    @Test
    fun `get tasks returns ok`() = testApplication {
        environment {
            config = createTestApplicationConfig(createInMemoryDbUrl())
        }
        application { routeTestModule(FakeTaskService()) }

        val response = client.get("/api/tasks")

        assertEquals(HttpStatusCode.OK, response.status)
        val tasks = json.decodeFromString<List<Task>>(response.bodyAsText())
        assertEquals(2, tasks.size)
    }

    @Test
    fun `post task returns created`() = testApplication {
        environment {
            config = createTestApplicationConfig(createInMemoryDbUrl())
        }
        application { routeTestModule(FakeTaskService()) }

        val response = client.post("/api/tasks") {
            header(HttpHeaders.Authorization, bearerToken)
            contentType(ContentType.Application.Json)
            setBody(
                """
                {
                  "title": "Write unit tests",
                  "description": "Cover route handlers without a database.",
                  "completed": false,
                  "categoryId": 1
                }
                """.trimIndent()
            )
        }

        assertEquals(HttpStatusCode.Created, response.status)
        val createdTask = json.decodeFromString<Task>(response.bodyAsText())
        assertEquals("Write unit tests", createdTask.title)
    }

    @Test
    fun `post task with invalid payload returns bad request`() = testApplication {
        environment {
            config = createTestApplicationConfig(createInMemoryDbUrl())
        }
        application { routeTestModule(FakeTaskService()) }

        val response = client.post("/api/tasks") {
            header(HttpHeaders.Authorization, bearerToken)
            contentType(ContentType.Application.Json)
            setBody(
                """
                {
                  "title": " ",
                  "description": "Broken input.",
                  "completed": false,
                  "categoryId": 1
                }
                """.trimIndent()
            )
        }

        assertEquals(HttpStatusCode.BadRequest, response.status)
        val error = json.decodeFromString<ErrorResponse>(response.bodyAsText())
        assertEquals("Task title must not be blank.", error.message)
    }

    @Test
    fun `put missing task returns not found`() = testApplication {
        environment {
            config = createTestApplicationConfig(createInMemoryDbUrl())
        }
        application { routeTestModule(FakeTaskService()) }

        val response = client.put("/api/tasks/999") {
            header(HttpHeaders.Authorization, bearerToken)
            contentType(ContentType.Application.Json)
            setBody(
                """
                {
                  "title": "Missing task",
                  "description": "Should fail.",
                  "completed": false,
                  "categoryId": 1
                }
                """.trimIndent()
            )
        }

        assertEquals(HttpStatusCode.NotFound, response.status)
        val error = json.decodeFromString<ErrorResponse>(response.bodyAsText())
        assertEquals("Task with id=999 was not found.", error.message)
    }

    @Test
    fun `delete task returns no content`() = testApplication {
        environment {
            config = createTestApplicationConfig(createInMemoryDbUrl())
        }
        application { routeTestModule(FakeTaskService()) }

        val deleteResponse = client.delete("/api/tasks/1") {
            header(HttpHeaders.Authorization, bearerToken)
        }

        assertEquals(HttpStatusCode.NoContent, deleteResponse.status)

        val getResponse = client.get("/api/tasks/1")
        assertEquals(HttpStatusCode.NotFound, getResponse.status)
    }

    @Test
    fun `get task with invalid id returns bad request`() = testApplication {
        environment {
            config = createTestApplicationConfig(createInMemoryDbUrl())
        }
        application { routeTestModule(FakeTaskService()) }

        val response = client.get("/api/tasks/not-a-number")

        assertEquals(HttpStatusCode.BadRequest, response.status)
        val error = json.decodeFromString<ErrorResponse>(response.bodyAsText())
        assertEquals("Path parameter 'id' must be a valid integer.", error.message)
    }

    private fun io.ktor.server.application.Application.routeTestModule(taskService: TaskService) {
        configureSerialization()
        configureStatusPages()
        configureSecurity(testJwtConfig)
        routing {
            route("/api") {
                taskRoutes(taskService)
            }
        }
    }
}

private class FakeTaskService : TaskService {
    private val tasks = linkedMapOf(
        1 to Task(1, "Seed task one", "First task", false, 1),
        2 to Task(2, "Seed task two", "Second task", true, 2)
    )
    private var nextId = 3

    override suspend fun getAll(categoryId: Int?): List<Task> =
        tasks.values.filter { categoryId == null || it.categoryId == categoryId }

    override suspend fun getById(id: Int): Task =
        tasks[id] ?: throw NotFoundException("Task with id=$id was not found.")

    override suspend fun create(request: TaskRequest): Task {
        val task = Task(
            id = nextId++,
            title = request.title.trim(),
            description = request.description?.trim(),
            completed = request.completed,
            categoryId = request.categoryId
        )
        tasks[task.id] = task
        return task
    }

    override suspend fun update(id: Int, request: TaskRequest): Task {
        if (!tasks.containsKey(id)) {
            throw NotFoundException("Task with id=$id was not found.")
        }

        val task = Task(
            id = id,
            title = request.title.trim(),
            description = request.description?.trim(),
            completed = request.completed,
            categoryId = request.categoryId
        )
        tasks[id] = task
        return task
    }

    override suspend fun delete(id: Int) {
        if (tasks.remove(id) == null) {
            throw NotFoundException("Task with id=$id was not found.")
        }
    }
}
