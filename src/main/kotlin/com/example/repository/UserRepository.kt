package com.example.repository

import com.example.database.DatabaseFactory.dbQuery
import com.example.database.UsersTable
import com.example.models.StoredUser
import org.jetbrains.exposed.dao.id.EntityID
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.insertAndGetId
import org.jetbrains.exposed.sql.selectAll

interface UserRepository {
    suspend fun getById(id: Int): StoredUser?
    suspend fun getByEmail(email: String): StoredUser?
    suspend fun create(email: String, fullName: String, passwordHash: String): StoredUser
}

class ExposedUserRepository : UserRepository {
    override suspend fun getById(id: Int): StoredUser? = dbQuery {
        UsersTable
            .selectAll()
            .where { UsersTable.id eq userEntityId(id) }
            .map { it.toStoredUser() }
            .singleOrNull()
    }

    override suspend fun getByEmail(email: String): StoredUser? = dbQuery {
        UsersTable
            .selectAll()
            .where { UsersTable.email eq email }
            .map { it.toStoredUser() }
            .singleOrNull()
    }

    override suspend fun create(email: String, fullName: String, passwordHash: String): StoredUser = dbQuery {
        val id = UsersTable.insertAndGetId {
            it[UsersTable.email] = email
            it[UsersTable.fullName] = fullName
            it[UsersTable.passwordHash] = passwordHash
        }.value

        StoredUser(
            id = id,
            email = email,
            fullName = fullName,
            passwordHash = passwordHash
        )
    }

    private fun ResultRow.toStoredUser(): StoredUser =
        StoredUser(
            id = this[UsersTable.id].value,
            email = this[UsersTable.email],
            fullName = this[UsersTable.fullName],
            passwordHash = this[UsersTable.passwordHash]
        )

    private fun userEntityId(id: Int): EntityID<Int> = EntityID(id, UsersTable)
}
