package org.packt.jooq.model.product

import jakarta.persistence.Column
import java.math.BigDecimal

data class UpdatedProducts(
    @Column(name = "product_id") val productId: Long,
    @Column(name = "product_name") val product: String,
    @Column(name = "obsolete_msrp") val previousMsrp: BigDecimal,
    @Column(name = "updated_msrp") val currentMsrp: BigDecimal
)