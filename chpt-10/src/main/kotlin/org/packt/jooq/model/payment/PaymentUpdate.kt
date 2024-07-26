package org.packt.jooq.model.payment

import java.math.BigDecimal
import java.time.LocalDateTime

data class PaymentUpdate(
    val customerNumber: Long,
    val checkNumber: String,
    val paymentDate: LocalDateTime?,
    val invoiceAmount: BigDecimal?,
    val cachingDate: LocalDateTime?,
    val version: Int,
) {
}