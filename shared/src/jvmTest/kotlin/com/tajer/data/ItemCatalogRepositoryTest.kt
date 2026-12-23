package com.tajer.data

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.tajer.db.TajerDatabase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ItemCatalogRepositoryTest {
    @Test
    fun savesListsAndDeactivatesItemInSqlite() {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        TajerDatabase.Schema.create(driver)
        val repository = ItemCatalogRepository(TajerDatabase(driver))
        val item = CatalogItemRecord(
            id = "item-1",
            organizationId = "org-1",
            sku = "SKU-1",
            name = "قهوة",
            unitName = "كيس",
            barcode = "12345",
            salePrice = "12.5000",
            isActive = true,
        )

        repository.save(item)

        val loaded = repository.list("org-1").single()
        assertEquals("قهوة", loaded.name)
        assertEquals("12.5000", loaded.salePrice)
        assertEquals("12345", loaded.barcode)
        assertTrue(repository.list("org-2").isEmpty())

        repository.deactivate("org-1", "item-1")
        assertFalse(repository.list("org-1").single().isActive)
        driver.close()
    }

    @Test
    fun rejectsInvalidMoneyBeforeWriting() {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        TajerDatabase.Schema.create(driver)
        val repository = ItemCatalogRepository(TajerDatabase(driver))
        val invalid = CatalogItemRecord("i", "o", "S", "Name", "piece", null, "NaN", true)

        kotlin.test.assertFailsWith<IllegalArgumentException> { repository.save(invalid) }
        assertTrue(repository.list("o").isEmpty())
        driver.close()
    }
}
