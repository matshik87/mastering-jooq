package org.packt.jooq.model.product

import jakarta.persistence.Column
import java.math.BigDecimal

data class DetailedProductSales(
    @Column(name = "product_line") val productLine: String,
    @Column(name = "code") val code: Long,
    @Column(name = "product_count") val amount: Int,
    @Column(name = "description") val description: String,
    @Column(name = "sales") val sales: BigDecimal
)
