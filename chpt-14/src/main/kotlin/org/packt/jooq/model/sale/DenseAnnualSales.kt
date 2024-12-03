package org.packt.jooq.model.sale

import jakarta.persistence.Column
import java.math.BigDecimal

data class DenseAnnualSales(
    @Column(name = "employee_number") val employee: Long,
    @Column(name = "fiscal_year") val year: Int,
    @Column(name = "sale") val saleAmount: BigDecimal,
    @Column(name = "sales_rank") val rank: Int
)