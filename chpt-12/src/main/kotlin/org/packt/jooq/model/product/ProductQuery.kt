package org.packt.jooq.model.product

import java.math.BigDecimal

data class ProductQuery(
    val startPrice: BigDecimal?,
    val endPrice: BigDecimal?,
    val productVendor: String?,
    val productScale: String?
)
