package com.tajer.data

import app.cash.sqldelight.db.SqlDriver
import com.tajer.db.TajerDatabase

fun interface SqlDriverFactory {
    fun createDriver(): SqlDriver
}

/** A platform-neutral database holder shared by Android and Windows. */
class LocalDatabase(driverFactory: SqlDriverFactory) {
    val database: TajerDatabase = TajerDatabase(driverFactory.createDriver())
}
