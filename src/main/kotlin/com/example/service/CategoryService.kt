package com.example.service

import com.example.models.Category
import com.example.models.CategoryRequest
import com.example.models.Task
import com.example.repository.CategoryRepository
import com.example.repository.TaskRepository
import com.example.validation.NotFoundException

interface CategoryService {
    suspend fun getAll(): List<Category>
    suspend fun getById(id: Int): Category
    suspend fun getTasks(categoryId: Int): List<Task>
    suspend fun create(request: CategoryRequest): Category
    suspend fun update(id: Int, request: CategoryRequest): Category
    suspend fun delete(id: Int)
}

class DefaultCategoryService(
    private val categoryRepository: CategoryRepository,
    private val taskRepository: TaskRepository
) : CategoryService {
    override suspend fun getAll(): List<Category> = categoryRepository.getAll()

    override suspend fun getById(id: Int): Category =
        categoryRepository.getById(id)
            ?: throw NotFoundException("Category with id=$id was not found.")

    override suspend fun getTasks(categoryId: Int): List<Task> {
        getById(categoryId)
        return taskRepository.getByCategoryId(categoryId)
    }

    override suspend fun create(request: CategoryRequest): Category =
        categoryRepository.create(request)

    override suspend fun update(id: Int, request: CategoryRequest): Category =
        categoryRepository.update(id, request)
            ?: throw NotFoundException("Category with id=$id was not found.")

    override suspend fun delete(id: Int) {
        val deleted = categoryRepository.delete(id)
        if (!deleted) {
            throw NotFoundException("Category with id=$id was not found.")
        }
    }
}
