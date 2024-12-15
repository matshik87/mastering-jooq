package org.packt.jooq.model.product

import jakarta.persistence.Column
import java.math.BigDecimal

data class ProductRanked(
    @Column(name = "rank_nr") val rank: Int,
    @Column(name = "product_line") val productType: String,
    @Column(name = "product_name") val name: String,
    @Column(name = "buy_price") val price: BigDecimal
)