package com.tajer.domain

/**
 * Stable domain representation for a catalog item.
 * Persistence and synchronization concerns belong in separate modules.
 */
data class Item(
    val id: String,
    val organizationId: String,
    val name: String,
    val sku: String? = null,
    val categoryId: String? = null,
    val baseUnitId: String,
    val isActive: Boolean = true,
) {
    init {
        require(id.isNotBlank()) { "Item id must not be blank" }
        require(organizationId.isNotBlank()) { "Organization id must not be blank" }
        require(name.isNotBlank()) { "Item name must not be blank" }
        require(baseUnitId.isNotBlank()) { "Base unit id must not be blank" }
    }
}

data class ItemUnit(
    val id: String,
    val itemId: String,
    val unitId: String,
    val conversionToBase: Double,
    val barcode: String? = null,
) {
    init {
        require(conversionToBase > 0.0 && conversionToBase.isFinite()) {
            "Unit conversion must be a finite positive number"
        }
    }
}
