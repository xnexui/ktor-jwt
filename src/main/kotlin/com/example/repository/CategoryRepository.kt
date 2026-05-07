package com.example.repository

import com.example.database.CategoriesTable
import com.example.database.DatabaseFactory.dbQuery
import com.example.models.Category
import com.example.models.CategoryRequest
import org.jetbrains.exposed.dao.id.EntityID
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.SortOrder
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.insertAndGetId
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.update

interface CategoryRepository {
    suspend fun getAll(): List<Category>
    suspend fun getById(id: Int): Category?
    suspend fun create(request: CategoryRequest): Category
    suspend fun update(id: Int, request: CategoryRequest): Category?
    suspend fun delete(id: Int): Boolean
}

class ExposedCategoryRepository : CategoryRepository {
    override suspend fun getAll(): List<Category> = dbQuery {
        CategoriesTable
            .selectAll()
            .orderBy(CategoriesTable.id, SortOrder.ASC)
            .map { it.toCategory() }
    }

    override suspend fun getById(id: Int): Category? = dbQuery {
        CategoriesTable
            .selectAll()
            .where { CategoriesTable.id eq categoryEntityId(id) }
            .map { it.toCategory() }
            .singleOrNull()
    }

    override suspend fun create(request: CategoryRequest): Category = dbQuery {
        val normalizedName = request.name.trim()
        val normalizedDescription = request.normalizedDescription()
        val id = CategoriesTable.insertAndGetId {
            it[name] = normalizedName
            it[description] = normalizedDescription
        }.value

        Category(id = id, name = normalizedName, description = normalizedDescription)
    }

    override suspend fun update(id: Int, request: CategoryRequest): Category? = dbQuery {
        val normalizedName = request.name.trim()
        val normalizedDescription = request.normalizedDescription()
        val updatedRows = CategoriesTable.update({ CategoriesTable.id eq categoryEntityId(id) }) {
            it[name] = normalizedName
            it[description] = normalizedDescription
        }

        if (updatedRows == 0) {
            null
        } else {
            Category(id = id, name = normalizedName, description = normalizedDescription)
        }
    }

    override suspend fun delete(id: Int): Boolean = dbQuery {
        CategoriesTable.deleteWhere { CategoriesTable.id eq categoryEntityId(id) } > 0
    }

    private fun ResultRow.toCategory(): Category =
        Category(
            id = this[CategoriesTable.id].value,
            name = this[CategoriesTable.name],
            description = this[CategoriesTable.description]
        )

    private fun categoryEntityId(id: Int): EntityID<Int> = EntityID(id, CategoriesTable)

    private fun CategoryRequest.normalizedDescription(): String? =
        description?.trim()?.takeIf { it.isNotEmpty() }
}
