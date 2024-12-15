package org.packt.jooq.model.product.ext

import jakarta.persistence.Column

data class AggregatedProducts(
    @Column(name = "product_name") val name: String?,
    @Column(name = "product_vendor") val vendor: String?,
    @Column(name = "quantity_in_stock") val quantity: Int?
)