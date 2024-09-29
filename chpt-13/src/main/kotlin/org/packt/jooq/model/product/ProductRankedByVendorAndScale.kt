package org.packt.jooq.model.product

import jakarta.persistence.Column

data class ProductRankedByVendorAndScale(
    @Column(name = "product_name") val name: String,
    @Column(name = "product_vendor") val vendor: String,
    @Column(name = "scale") val scale: String?,
    @Column(name = "ranked") val ranked: Int
)