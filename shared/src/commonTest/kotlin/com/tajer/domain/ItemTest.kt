package com.tajer.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class ItemTest {
    @Test
    fun itemPreservesCatalogFields() {
        val item = Item(
            id = "item-1",
            organizationId = "org-1",
            name = "قلم",
            baseUnitId = "piece",
        )
        assertEquals("قلم", item.name)
        assertEquals("org-1", item.organizationId)
    }

    @Test
    fun rejectsBlankName() {
        assertFailsWith<IllegalArgumentException> {
            Item(
                id = "item-1",
                organizationId = "org-1",
                name = " ",
                baseUnitId = "piece",
            )
        }
    }

    @Test
    fun rejectsInvalidUnitConversion() {
        assertFailsWith<IllegalArgumentException> {
            ItemUnit("iu-1", "item-1", "box", 0.0)
        }
    }
}
