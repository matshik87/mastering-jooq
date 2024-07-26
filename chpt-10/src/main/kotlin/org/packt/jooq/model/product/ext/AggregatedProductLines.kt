package org.packt.jooq.model.product.ext

import jakarta.persistence.Column

data class AggregatedProductLines(
    @Column(name = "product_line") val line: String?,
    @Column(name = "text_description") val description: String?,
    val products: List<AggregatedProducts>?
)