package com.example.database

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import kotlinx.coroutines.Dispatchers
import org.jetbrains.exposed.dao.id.EntityID
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.Transaction
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.insertAndGetId
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction
import org.jetbrains.exposed.sql.transactions.transaction

object DatabaseFactory {
    private lateinit var database: Database
    private var dataSource: HikariDataSource? = null

    fun init(config: DatabaseConfig) {
        close()

        val hikariConfig = HikariConfig().apply {
            driverClassName = config.driverClassName
            jdbcUrl = config.jdbcUrl
            username = config.username
            password = config.password
            maximumPoolSize = config.maximumPoolSize
            isAutoCommit = false
            transactionIsolation = "TRANSACTION_REPEATABLE_READ"
            validate()
        }

        val hikariDataSource = HikariDataSource(hikariConfig)
        database = Database.connect(hikariDataSource)
        dataSource = hikariDataSource

        transaction(database) {
            SchemaUtils.create(UsersTable, CategoriesTable, TasksTable)
            seedData()
        }
    }

    suspend fun <T> dbQuery(block: suspend Transaction.() -> T): T {
        check(::database.isInitialized) { "Database has not been initialized." }
        return newSuspendedTransaction(Dispatchers.IO, database) { block() }
    }

    fun close() {
        val currentDataSource = dataSource
        if (currentDataSource != null && !currentDataSource.isClosed) {
            currentDataSource.close()
        }
        dataSource = null
    }

    private fun Transaction.seedData() {
        if (CategoriesTable.selectAll().limit(1).firstOrNull() != null) {
            return
        }

        val backendId = insertCategory("Backend", "Ktor, Exposed, and database tasks.")
        val frontendId = insertCategory("Frontend", "UI polish and client integration.")
        val devOpsId = insertCategory("DevOps", "Infrastructure, CI, and deployment work.")
        val qaId = insertCategory("QA", "Testing scenarios and regression checks.")
        val analyticsId = insertCategory("Analytics", "Dashboards, reporting, and metrics.")

        insertTask("Model category endpoints", "Wire CRUD routes for categories.", true, backendId)
        insertTask("Persist tasks in database", "Move task storage from memory to SQL.", false, backendId)
        insertTask("Design dashboard cards", "Refine the visual hierarchy for KPI cards.", false, frontendId)
        insertTask("Connect filter UI", "Expose category filtering in the client app.", true, frontendId)
        insertTask("Prepare staging database", "Provision connection settings for staging.", false, devOpsId)
        insertTask("Review CI logs", "Investigate slow integration test jobs.", false, devOpsId)
        insertTask("Write API smoke tests", "Cover CRUD and related-resource endpoints.", true, qaId)
        insertTask("Verify constraint handling", "Check conflict responses for FK violations.", false, qaId)
        insertTask("Track completion ratio", "Report finished versus pending tasks.", false, analyticsId)
        insertTask("Add seed data checks", "Verify initial records appear after startup.", true, analyticsId)
    }

    private fun Transaction.insertCategory(name: String, description: String): EntityID<Int> =
        CategoriesTable.insertAndGetId {
            it[CategoriesTable.name] = name
            it[CategoriesTable.description] = description
        }

    private fun Transaction.insertTask(
        title: String,
        description: String,
        completed: Boolean,
        categoryId: EntityID<Int>
    ) {
        TasksTable.insert {
            it[TasksTable.title] = title
            it[TasksTable.description] = description
            it[TasksTable.completed] = completed
            it[TasksTable.categoryId] = categoryId
        }
    }
}
