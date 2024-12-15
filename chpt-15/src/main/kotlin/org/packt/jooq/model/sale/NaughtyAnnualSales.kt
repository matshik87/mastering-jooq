package org.packt.jooq.model.sale

import jakarta.persistence.Column
import java.math.BigDecimal

data class NaughtyAnnualSales(
    @Column(name = "fiscal_year") val year: Long,
    @Column(name = "harmonic_mean") val harmonic: BigDecimal?,
    @Column(name = "geometric_mean") val geometric: BigDecimal?
) {
}