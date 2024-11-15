package org.packt.jooq.model.sale

import jakarta.persistence.Column

data class MomSaleResult(
    @Column(name = "fiscal_month") val month: Int,
    @Column(name = "fiscal_year") val year: Int,
    @Column(name = "current_sale") val salesCurrentMonth: Double,
    @Column(name = "mom") val momRate: String?
)