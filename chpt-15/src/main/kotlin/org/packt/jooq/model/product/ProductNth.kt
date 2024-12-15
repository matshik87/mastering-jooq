package org.packt.jooq.model.product

import jakarta.persistence.Column
import java.math.BigDecimal

data class ProductNth(
    @Column(name = "product_line") val productLine: String,
    @Column(name = "product_name") val productName: String,
    @Column(name = "buy_price") val unitPrice: BigDecimal,
    @Column(name = "second_most_expensive_product") val secondProductName: String,
    @Column(name = "second_most_expensive_unit_price") val secondProductPrice: BigDecimal,
)