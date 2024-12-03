package org.packt.jooq.model.payment

import jakarta.persistence.Column
import java.math.BigDecimal
import java.time.LocalDateTime

data class PaymentDetails(
    val customerNumber: Long?, val checkNumber: String?,
    val paymentDate: LocalDateTime?,
    val invoiceAmount: BigDecimal?,
    val cachingDate: LocalDateTime?,
    val version: Int?,
    @Column(name = "modified") val modificationDate: LocalDateTime?
) {
}