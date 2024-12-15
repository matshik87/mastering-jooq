package org.packt.jooq.model.sale

import jakarta.persistence.Column
import java.math.BigDecimal

data class SaleAnnualRatio(
    @Column(name = "employee_number") val employeeNumber: String,
    @Column(name = "fiscal_year") val year: Int,
    @Column(name = "sale") val sale: BigDecimal,
    @Column(name = "ratio_to_report") val ratio: BigDecimal?
)