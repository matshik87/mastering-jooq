package org.packt.jooq.repository

import org.jooq.DSLContext
import org.packt.jooq.api.responses.InvoiceToDate
import org.packt.jooq.model.schema.tables.references.PAYMENT
import org.springframework.stereotype.Repository
import java.time.LocalDate

@Repository
class PaymentRepository(private val context: DSLContext) {
    fun getPaymentsForCustomer(customerNumber: Long): List<InvoiceToDate> {
        return context.select(
                PAYMENT.INVOICE_AMOUNT.cast(String::class.java).`as`("invoiceAmount"),
                PAYMENT.CACHING_DATE.cast(LocalDate::class.java).`as`("cachingDate")
        )
                .from(PAYMENT)
                .where(PAYMENT.CUSTOMER_NUMBER.eq(customerNumber))
                .fetch { InvoiceToDate(it.value1(), it.value2()) }
    }

    fun getPaymentsForCustomer2(customerNumber: Long): List<InvoiceToDate> {
        return context.select(
                PAYMENT.INVOICE_AMOUNT.coerce(String::class.java).`as`("invoiceAmount"),
                PAYMENT.CACHING_DATE.coerce(LocalDate::class.java).`as`("cachingDate")
        )
                .from(PAYMENT)
                .where(PAYMENT.CUSTOMER_NUMBER.eq(customerNumber))
                .fetch { InvoiceToDate(it.value1(), it.value2()) }
    }
}