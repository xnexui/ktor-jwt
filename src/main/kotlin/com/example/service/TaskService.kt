package com.example.service

import com.example.models.Task
import com.example.models.TaskRequest
import com.example.repository.CategoryRepository
import com.example.repository.TaskRepository
import com.example.validation.NotFoundException

interface TaskService {
    suspend fun getAll(categoryId: Int? = null): List<Task>
    suspend fun getById(id: Int): Task
    suspend fun create(request: TaskRequest): Task
    suspend fun update(id: Int, request: TaskRequest): Task
    suspend fun delete(id: Int)
}

class DefaultTaskService(
    private val taskRepository: TaskRepository,
    private val categoryRepository: CategoryRepository
) : TaskService {
    override suspend fun getAll(categoryId: Int?): List<Task> {
        if (categoryId != null) {
            requireCategory(categoryId)
        }
        return taskRepository.getAll(categoryId)
    }

    override suspend fun getById(id: Int): Task =
        taskRepository.getById(id)
            ?: throw NotFoundException("Task with id=$id was not found.")

    override suspend fun create(request: TaskRequest): Task {
        requireCategory(request.categoryId)
        return taskRepository.create(request)
    }

    override suspend fun update(id: Int, request: TaskRequest): Task {
        requireCategory(request.categoryId)
        return taskRepository.update(id, request)
            ?: throw NotFoundException("Task with id=$id was not found.")
    }

    override suspend fun delete(id: Int) {
        val deleted = taskRepository.delete(id)
        if (!deleted) {
            throw NotFoundException("Task with id=$id was not found.")
        }
    }

    private suspend fun requireCategory(categoryId: Int) {
        categoryRepository.getById(categoryId)
            ?: throw NotFoundException("Category with id=$categoryId was not found.")
    }
}
