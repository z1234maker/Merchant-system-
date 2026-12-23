package com.tajer.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.tajer.data.AndroidSqlDriverFactory
import com.tajer.data.ItemCatalogRepository
import com.tajer.data.LocalDatabase

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = ItemCatalogRepository(LocalDatabase(AndroidSqlDriverFactory(applicationContext)).database)
        setContent { App(repository) }
    }
}
