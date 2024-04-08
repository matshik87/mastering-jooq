package org.packt.jooq.repository.payment

import org.packt.jooq.api.responses.InvoiceToDate
import org.packt.jooq.api.responses.PaymentAmountWithDate
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

interface PaymentRepository {
    fun getPaymentsForCustomer(customerNumber: Long): List<InvoiceToDate>

    fun getPaymentsForCustomer2(customerNumber: Long): List<InvoiceToDate>

    fun getPaymentsByDate(date: LocalDate): List<PaymentAmountWithDate>

    fun getInvoicesForDate(date: LocalDateTime): List<BigDecimal?>
}