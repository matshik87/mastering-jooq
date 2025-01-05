package org.packt.jooq.repository.payment

import org.packt.jooq.api.responses.InvoiceToDate
import org.packt.jooq.api.responses.PaymentAmountWithDate
import org.packt.jooq.model.payment.NewPayment
import org.packt.jooq.model.payment.PaymentDetails
import org.packt.jooq.model.payment.PaymentUpdate
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

interface PaymentRepository {
    fun getPaymentsForCustomer(customerNumber: Long): List<InvoiceToDate>

    fun getPaymentsForCustomer2(customerNumber: Long): List<InvoiceToDate>

    fun getPaymentsByDate(date: LocalDate): List<PaymentAmountWithDate>

    fun getInvoicesForDate(date: LocalDateTime): List<BigDecimal?>

    fun createNewPayment(newPayment: NewPayment): PaymentDetails?

    fun updatePayment(payment: PaymentUpdate): PaymentDetails?

    fun getSinglePaymentDetails(customerNumber: Long, checkNumber: String): PaymentDetails
    fun removePayment(payment: PaymentDetails): Unit

    fun retrieveAll(): List<PaymentDetails>
}