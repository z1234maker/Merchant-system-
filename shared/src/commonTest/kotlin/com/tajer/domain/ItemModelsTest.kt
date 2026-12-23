package com.tajer.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ItemModelsTest {
    @Test
    fun itemSupportsMultipleUnitsAndBaseUnit() {
        val item = Item(
            id = "item-1",
            organizationId = "org-1",
            sku = "SKU-001",
            name = "قهوة",
            units = listOf(
                ItemUnit("iu-1", "u-1", "حبة", "1", isBase = true, isSales = true),
                ItemUnit("iu-2", "u-2", "كرتون", "24", isPurchase = true, isSales = true)
            )
        )

        assertEquals(2, item.units.size)
        assertTrue(item.units.single { it.isBase }.conversionToBase == "1")
    }
}
