package org.packt.jooq.model.sale

import jakarta.persistence.Column
import java.math.BigDecimal
import java.time.Year

data class RankedSalesByYear(
    @Column(name = "employee_number") val id: Long,
    @Column(name = "fiscal_year") val year: Year,
    @Column(name = "total_sale") val totalSale: BigDecimal,
    @Column(name = "sale_rank") val rank: Int
)