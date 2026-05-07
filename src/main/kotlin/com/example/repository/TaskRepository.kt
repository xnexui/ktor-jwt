package com.example.repository

import com.example.database.CategoriesTable
import com.example.database.DatabaseFactory.dbQuery
import com.example.database.TasksTable
import com.example.models.Task
import com.example.models.TaskRequest
import org.jetbrains.exposed.dao.id.EntityID
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.SortOrder
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.insertAndGetId
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.update

interface TaskRepository {
    suspend fun getAll(categoryId: Int? = null): List<Task>
    suspend fun getById(id: Int): Task?
    suspend fun getByCategoryId(categoryId: Int): List<Task>
    suspend fun create(request: TaskRequest): Task
    suspend fun update(id: Int, request: TaskRequest): Task?
    suspend fun delete(id: Int): Boolean
}

class ExposedTaskRepository : TaskRepository {
    override suspend fun getAll(categoryId: Int?): List<Task> = dbQuery {
        val query = if (categoryId == null) {
            TasksTable.selectAll()
        } else {
            TasksTable.selectAll().where { TasksTable.categoryId eq categoryEntityId(categoryId) }
        }

        query
            .orderBy(TasksTable.id, SortOrder.ASC)
            .map { it.toTask() }
    }

    override suspend fun getById(id: Int): Task? = dbQuery {
        TasksTable
            .selectAll()
            .where { TasksTable.id eq taskEntityId(id) }
            .map { it.toTask() }
            .singleOrNull()
    }

    override suspend fun getByCategoryId(categoryId: Int): List<Task> = dbQuery {
        TasksTable
            .selectAll()
            .where { TasksTable.categoryId eq categoryEntityId(categoryId) }
            .orderBy(TasksTable.id, SortOrder.ASC)
            .map { it.toTask() }
    }

    override suspend fun create(request: TaskRequest): Task = dbQuery {
        val normalizedTitle = request.title.trim()
        val normalizedDescription = request.normalizedDescription()
        val id = TasksTable.insertAndGetId {
            it[title] = normalizedTitle
            it[description] = normalizedDescription
            it[completed] = request.completed
            it[categoryId] = categoryEntityId(request.categoryId)
        }.value

        Task(
            id = id,
            title = normalizedTitle,
            description = normalizedDescription,
            completed = request.completed,
            categoryId = request.categoryId
        )
    }

    override suspend fun update(id: Int, request: TaskRequest): Task? = dbQuery {
        val normalizedTitle = request.title.trim()
        val normalizedDescription = request.normalizedDescription()
        val updatedRows = TasksTable.update({ TasksTable.id eq taskEntityId(id) }) {
            it[title] = normalizedTitle
            it[description] = normalizedDescription
            it[completed] = request.completed
            it[categoryId] = categoryEntityId(request.categoryId)
        }

        if (updatedRows == 0) {
            null
        } else {
            Task(
                id = id,
                title = normalizedTitle,
                description = normalizedDescription,
                completed = request.completed,
                categoryId = request.categoryId
            )
        }
    }

    override suspend fun delete(id: Int): Boolean = dbQuery {
        TasksTable.deleteWhere { TasksTable.id eq taskEntityId(id) } > 0
    }

    private fun ResultRow.toTask(): Task =
        Task(
            id = this[TasksTable.id].value,
            title = this[TasksTable.title],
            description = this[TasksTable.description],
            completed = this[TasksTable.completed],
            categoryId = this[TasksTable.categoryId].value
        )

    private fun categoryEntityId(id: Int): EntityID<Int> = EntityID(id, CategoriesTable)

    private fun taskEntityId(id: Int): EntityID<Int> = EntityID(id, TasksTable)

    private fun TaskRequest.normalizedDescription(): String? =
        description?.trim()?.takeIf { it.isNotEmpty() }
}
