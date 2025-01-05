package org.packt.jooq.model.product

import jakarta.persistence.Column

data class ProductAsTable(
    @Column(name = "p_id") val productId: Long,
    @Column(name = "p_name") val productName: String,
    @Column(name = "p_line") val productLine: String,
)