package org.packt.jooq.model.various

import jakarta.persistence.Column
import java.math.BigDecimal
import java.time.LocalDateTime

data class PaymentData(
    val customerNumber: String?,
    @Column(name = "invoice_amount") val amount: BigDecimal?,
    val cachingDate: LocalDateTime?,
    val transactions: List<BankData>
)