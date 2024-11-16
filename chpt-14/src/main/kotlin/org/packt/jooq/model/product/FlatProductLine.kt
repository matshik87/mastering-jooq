package org.packt.jooq.model.product

data class FlatProductLine(
    val productLine: String, val code: Long, val productName: String, val productVendor: String,
    val quantityInStock: Int
) {
}