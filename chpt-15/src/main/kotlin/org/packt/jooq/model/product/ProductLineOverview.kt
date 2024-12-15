package org.packt.jooq.model.product

import jakarta.persistence.Column
import java.math.BigDecimal

data class ProductLineOverview(
    @Column(name = "product_line") val productType: String,
    @Column(name = "product_name") val productName: String,
    @Column(name = "buy_price") val unitPrice: BigDecimal,
    @Column(name = "cheapest") val cheapestProduct: String,
    @Column(name = "most_expensive") val mostExpensiveProduct: String
)