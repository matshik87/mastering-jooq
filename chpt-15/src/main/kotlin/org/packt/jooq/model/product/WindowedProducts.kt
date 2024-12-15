package org.packt.jooq.model.product

import jakarta.persistence.Column
import java.math.BigDecimal

data class WindowedProducts(
    @Column(name = "seq_nbr") val sequence: Long,
    @Column(name = "product_name") val productName: String,
    @Column(name = "buy_price") val price: BigDecimal
)
