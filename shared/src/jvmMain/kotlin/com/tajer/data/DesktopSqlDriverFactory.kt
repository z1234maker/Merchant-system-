package com.tajer.data

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.tajer.db.TajerDatabase

class DesktopSqlDriverFactory(
    private val databaseUrl: String = "jdbc:sqlite:tajer.db"
) : SqlDriverFactory {
    override fun createDriver(): SqlDriver =
        JdbcSqliteDriver(databaseUrl, schema = TajerDatabase.Schema)
}
