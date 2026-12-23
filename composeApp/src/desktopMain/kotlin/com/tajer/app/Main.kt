package com.tajer.app

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.tajer.data.DesktopSqlDriverFactory
import com.tajer.data.ItemCatalogRepository
import com.tajer.data.LocalDatabase

fun main() = application {
    val repository = ItemCatalogRepository(LocalDatabase(DesktopSqlDriverFactory()).database)
    Window(
        onCloseRequest = ::exitApplication,
        title = "نظام التاجر"
    ) {
        App(repository)
    }
}
