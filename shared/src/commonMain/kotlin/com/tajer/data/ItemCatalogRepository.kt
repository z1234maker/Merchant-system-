package com.tajer.data

import com.tajer.db.TajerDatabase
import kotlin.random.Random

/** Local catalog record. Prices remain decimal text at the storage boundary. */
data class CatalogItemRecord(
    val id: String,
    val organizationId: String,
    val sku: String,
    val name: String,
    val unitName: String,
    val barcode: String?,
    val salePrice: String?,
    val isActive: Boolean,
)

class ItemCatalogRepository(private val database: TajerDatabase) {
    fun list(organizationId: String): List<CatalogItemRecord> {
        require(organizationId.isNotBlank()) { "Organization id is required" }
        return database.itemQueries.selectAllItemsByOrg(organizationId).executeAsList().map { row ->
            CatalogItemRecord(
                id = row.id,
                organizationId = row.organizationId,
                sku = row.sku,
                name = row.name,
                unitName = row.unitName,
                barcode = row.barcode,
                salePrice = row.salePrice,
                isActive = row.isActive,
            )
        }
    }

    /** Inserts or updates a local catalog item. SKU is unique within the organization. */
    fun save(item: CatalogItemRecord) {
        validate(item)
        val existing = database.itemQueries.selectAllItemsByOrg(item.organizationId)
            .executeAsList().any { it.id == item.id }
        if (existing) {
            database.itemQueries.updateItem(
                organizationId = item.organizationId,
                sku = item.sku,
                name = item.name,
                unitName = item.unitName,
                barcode = item.barcode,
                salePrice = item.salePrice,
                categoryId = null,
                itemType = "stock",
                tracksInventory = true,
                isActive = item.isActive,
                id = item.id,
            )
        } else {
            database.itemQueries.insertItem(
                id = item.id,
                organizationId = item.organizationId,
                sku = item.sku,
                name = item.name,
                unitName = item.unitName,
                barcode = item.barcode,
                salePrice = item.salePrice,
                categoryId = null,
                itemType = "stock",
                tracksInventory = true,
                isActive = item.isActive,
            )
        }
    }

    fun deactivate(organizationId: String, id: String) {
        require(organizationId.isNotBlank()) { "Organization id is required" }
        require(id.isNotBlank()) { "Item id is required" }
        database.itemQueries.deactivateItem(organizationId = organizationId, id = id)
    }

    private fun validate(item: CatalogItemRecord) {
        require(item.id.isNotBlank()) { "Item id is required" }
        require(item.organizationId.isNotBlank()) { "Organization id is required" }
        require(item.sku.isNotBlank()) { "SKU is required" }
        require(item.name.isNotBlank()) { "Item name is required" }
        require(item.unitName.isNotBlank()) { "Base unit is required" }
        require(item.salePrice == null || isNonNegativeDecimal(item.salePrice)) {
            "Sale price must be a non-negative decimal with up to four fractional digits"
        }
    }
}

/** Generates a UUID-shaped local identifier without introducing platform dependencies. */
fun newLocalItemId(): String {
    val hex = buildString(32) { repeat(32) { append(Random.nextInt(16).toString(16)) } }
    return "${hex.substring(0, 8)}-${hex.substring(8, 12)}-4${hex.substring(13, 16)}-a${hex.substring(17, 20)}-${hex.substring(20, 32)}"
}

/** Strict decimal validation; avoids binary floating-point parsing for monetary input. */
fun isNonNegativeDecimal(value: String): Boolean {
    if (value.isEmpty()) return false
    var decimalPointSeen = false
    var digitsBeforePoint = 0
    var digitsAfterPoint = 0
    for (character in value) {
        when {
            character in '0'..'9' -> if (decimalPointSeen) digitsAfterPoint++ else digitsBeforePoint++
            character == '.' && !decimalPointSeen -> decimalPointSeen = true
            else -> return false
        }
    }
    return digitsBeforePoint > 0 && (!decimalPointSeen || (digitsAfterPoint in 1..4))
}
