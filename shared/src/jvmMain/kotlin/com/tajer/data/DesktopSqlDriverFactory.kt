package com.tajer.data

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.tajer.db.TajerDatabase
import java.io.File

class DesktopSqlDriverFactory(
    private val databaseUrl: String = defaultDatabaseUrl()
) : SqlDriverFactory {
    override fun createDriver(): SqlDriver {
        val databasePath = databaseUrl.removePrefix("jdbc:sqlite:")
        if (databasePath != ":memory:") {
            File(databasePath).absoluteFile.parentFile?.let { directory ->
                check(directory.exists() || directory.mkdirs()) { "Cannot create Tajer data directory: $directory" }
            }
        }
        return JdbcSqliteDriver(databaseUrl, schema = TajerDatabase.Schema)
    }
}

private fun defaultDatabaseUrl(): String {
    val appData = System.getenv("LOCALAPPDATA")?.takeIf(String::isNotBlank)
        ?.let { File(it, "TajerSystem") }
        ?: File(System.getProperty("user.home"), ".tajer")
    return "jdbc:sqlite:${File(appData, "tajer.db").absolutePath}"
}
