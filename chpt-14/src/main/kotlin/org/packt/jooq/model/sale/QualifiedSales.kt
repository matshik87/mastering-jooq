package org.packt.jooq.model.sale

import jakarta.persistence.Column

data class QualifiedSales(
    @Column(name = "name") val employeeName: String,
    @Column(name = "sale") val sales: Double,
    @Column(name = "fiscal_year") val fiscalYear: Int
)
