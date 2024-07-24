package org.packt.jooq.model.payment

import java.math.BigDecimal
import java.time.LocalDateTime

data class NewPayment(
    val customerNumber: Long,
    val checkNumber: String,
    val invoiceAmount: BigDecimal,
    val paymentDate: LocalDateTime?,
    val cachingDate: LocalDateTime?,
)