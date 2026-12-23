package com.tajer.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun App() {
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.fillMaxSize().padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("نظام التاجر", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "إدارة أعمالك ومخزونك وحساباتك من Android وWindows",
                    style = MaterialTheme.typography.bodyLarge
                )
                listOf(
                    "الأصناف والوحدات",
                    "المخازن والمخزون",
                    "المبيعات والمشتريات",
                    "العملاء والموردون",
                    "الحسابات والتقارير"
                ).forEach { title ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = title,
                            modifier = Modifier.padding(PaddingValues(16.dp)),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
                Text(
                    "الإصدار التأسيسي — يجري تنفيذ وحدات النظام وقاعدة البيانات.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
