package com.tajer.domain

/**
 * Shared item and unit definitions used by Android and Windows.
 * Quantities and conversion factors use decimal strings at API boundaries
 * to avoid floating-point rounding in commercial calculations.
 */
data class CatalogItemDefinition(
    val id: String,
    val organizationId: String,
    val sku: String,
    val name: String,
    val categoryId: String? = null,
    val itemType: ItemType = ItemType.STOCK,
    val tracksInventory: Boolean = true,
    val isActive: Boolean = true,
    val units: List<CatalogItemUnitDefinition> = emptyList()
)

enum class ItemType { STOCK, SERVICE, COMPOSITE }

data class CatalogItemUnitDefinition(
    val id: String,
    val unitId: String,
    val unitName: String,
    val conversionToBase: String,
    val isBase: Boolean = false,
    val isPurchase: Boolean = false,
    val isSales: Boolean = false,
    val barcode: String? = null
)
