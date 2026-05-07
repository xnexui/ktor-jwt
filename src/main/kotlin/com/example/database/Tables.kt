package com.example.database

import org.jetbrains.exposed.dao.id.IntIdTable
import org.jetbrains.exposed.sql.ReferenceOption

object UsersTable : IntIdTable("users") {
    val email = varchar("email", 150).uniqueIndex()
    val fullName = varchar("full_name", 100)
    val passwordHash = varchar("password_hash", 60)
}

object CategoriesTable : IntIdTable("categories") {
    val name = varchar("name", 100).uniqueIndex()
    val description = varchar("description", 255).nullable()
}

object TasksTable : IntIdTable("tasks") {
    val title = varchar("title", 150)
    val description = text("description").nullable()
    val completed = bool("completed").default(false)
    val categoryId = reference("category_id", CategoriesTable, onDelete = ReferenceOption.RESTRICT, onUpdate = ReferenceOption.CASCADE)
}
