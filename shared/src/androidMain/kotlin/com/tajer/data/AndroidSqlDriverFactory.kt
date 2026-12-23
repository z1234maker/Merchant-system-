package com.tajer.data

import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.tajer.db.TajerDatabase

class AndroidSqlDriverFactory(
    private val context: Context
) : SqlDriverFactory {
    override fun createDriver(): SqlDriver =
        AndroidSqliteDriver(TajerDatabase.Schema, context, "tajer.db")
}
