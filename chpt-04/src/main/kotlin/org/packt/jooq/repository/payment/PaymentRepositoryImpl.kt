package org.packt.jooq.repository.payment

import org.jooq.DSLContext
import org.jooq.impl.DAOImpl
import org.jooq.impl.DSL
import org.packt.jooq.api.responses.InvoiceToDate
import org.packt.jooq.api.responses.PaymentAmountWithDate
import org.packt.jooq.model.schema.tables.pojos.Payment
import org.packt.jooq.model.schema.tables.records.PaymentRecord
import org.packt.jooq.model.schema.tables.references.PAYMENT
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

@Transactional(readOnly = true)
@Repository
class PaymentRepositoryImpl(private val context: DSLContext)
    : DAOImpl<PaymentRecord, Payment, PaymentKey>(PAYMENT, Payment::class.java, context.configuration()),
        PaymentRepository {
    override fun getPaymentsForCustomer(customerNumber: Long): List<InvoiceToDate> {
        return context.select(
                PAYMENT.INVOICE_AMOUNT.cast(String::class.java).`as`("invoiceAmount"),
                PAYMENT.CACHING_DATE.cast(LocalDate::class.java).`as`("cachingDate")
        )
                .from(PAYMENT)
                .where(PAYMENT.CUSTOMER_NUMBER.eq(customerNumber))
                .fetch { InvoiceToDate(it.value1(), it.value2()) }
    }

    override fun getPaymentsForCustomer2(customerNumber: Long): List<InvoiceToDate> {
        return context.select(
                PAYMENT.INVOICE_AMOUNT.coerce(String::class.java).`as`("invoiceAmount"),
                PAYMENT.CACHING_DATE.coerce(LocalDate::class.java).`as`("cachingDate")
        )
                .from(PAYMENT)
                .where(PAYMENT.CUSTOMER_NUMBER.eq(customerNumber))
                .fetch { InvoiceToDate(it.value1(), it.value2()) }
    }

    override fun getPaymentsByDate(date: LocalDate): List<PaymentAmountWithDate> {
        return context.select(PAYMENT.INVOICE_AMOUNT, PAYMENT.PAYMENT_DATE.cast(LocalDate::class.java).`as`("date"))
                .from(PAYMENT)
                .where(PAYMENT.PAYMENT_DATE.cast(LocalDate::class.java).eq(date))
                .fetch { PaymentAmountWithDate(it!!.value1(), it.value2()) }
    }

    override fun getInvoicesForDate(date: LocalDateTime): List<BigDecimal?> {
        return context.select(PAYMENT.INVOICE_AMOUNT)
                .from(PAYMENT)
                .where(DSL.`val`(date).between(PAYMENT.PAYMENT_DATE, PAYMENT.CACHING_DATE))
                .map { it.value1() }
                .toList()
    }

    override fun getId(instance: Payment?): PaymentKey {
        return PaymentKey(instance?.customerNumber, instance?.checkNumber)
    }
}