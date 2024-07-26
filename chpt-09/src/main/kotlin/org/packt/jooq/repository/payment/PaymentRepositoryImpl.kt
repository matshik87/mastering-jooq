package org.packt.jooq.repository.payment

import org.jooq.DSLContext
import org.jooq.Field
import org.jooq.impl.DAOImpl
import org.jooq.impl.DSL
import org.packt.jooq.api.responses.InvoiceToDate
import org.packt.jooq.api.responses.PaymentAmountWithDate
import org.packt.jooq.model.error.OptimisticLockException
import org.packt.jooq.model.error.ResourceNotFoundException
import org.packt.jooq.model.payment.NewPayment
import org.packt.jooq.model.payment.PaymentDetails
import org.packt.jooq.model.payment.PaymentUpdate
import org.packt.jooq.model.schema.tables.pojos.Payment
import org.packt.jooq.model.schema.tables.records.PaymentRecord
import org.packt.jooq.model.schema.tables.references.PAYMENT
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

@Repository
class PaymentRepositoryImpl(private val context: DSLContext) :
    DAOImpl<PaymentRecord, Payment, PaymentKey>(PAYMENT, Payment::class.java, context.configuration()),
    PaymentRepository {
    private val logger: Logger = LoggerFactory.getLogger(this::class.java)

    @Transactional(readOnly = true)
    override fun getPaymentsForCustomer(customerNumber: Long): List<InvoiceToDate> {
        return context.select(
            PAYMENT.INVOICE_AMOUNT.cast(String::class.java).`as`("invoiceAmount"),
            PAYMENT.CACHING_DATE.cast(LocalDate::class.java).`as`("cachingDate")
        )
            .from(PAYMENT)
            .where(PAYMENT.CUSTOMER_NUMBER.eq(customerNumber))
            .fetch { InvoiceToDate(it.value1(), it.value2()) }
    }

    @Transactional(readOnly = true)
    override fun getPaymentsForCustomer2(customerNumber: Long): List<InvoiceToDate> {
        return context.select(
            PAYMENT.INVOICE_AMOUNT.coerce(String::class.java).`as`("invoiceAmount"),
            PAYMENT.CACHING_DATE.coerce(LocalDate::class.java).`as`("cachingDate")
        )
            .from(PAYMENT)
            .where(PAYMENT.CUSTOMER_NUMBER.eq(customerNumber))
            .fetch { InvoiceToDate(it.value1(), it.value2()) }
    }

    @Transactional(readOnly = true)
    override fun getPaymentsByDate(date: LocalDate): List<PaymentAmountWithDate> {
        return context.select(PAYMENT.INVOICE_AMOUNT, PAYMENT.PAYMENT_DATE.cast(LocalDate::class.java).`as`("date"))
            .from(PAYMENT)
            .where(PAYMENT.PAYMENT_DATE.cast(LocalDate::class.java).eq(date))
            .fetch { PaymentAmountWithDate(it!!.value1(), it.value2()) }
    }

    @Transactional(readOnly = true)
    override fun getInvoicesForDate(date: LocalDateTime): List<BigDecimal?> {
        return context.select(PAYMENT.INVOICE_AMOUNT)
            .from(PAYMENT)
            .where(DSL.`val`(date).between(PAYMENT.PAYMENT_DATE, PAYMENT.CACHING_DATE))
            .map { it.value1() }
            .toList()
    }

    override fun getSinglePaymentDetails(customerNumber: Long, checkNumber: String): PaymentDetails {
        return getPaymentRecordByCustomerNumberAndCheckNumber(customerNumber, checkNumber)
            .fetchOptional { it.into(PaymentDetails::class.java) }
            .orElseThrow {
                ResourceNotFoundException(
                    "Could not find payment for customer $customerNumber by check number $checkNumber"
                )
            }
    }

    override fun createNewPayment(newPayment: NewPayment): PaymentDetails? {
        return context.transactionResult { transactional ->
            val newRecord = DSL.using(transactional).newRecord(PAYMENT)
            newRecord.set(PAYMENT.CUSTOMER_NUMBER, newPayment.customerNumber)
            newRecord.set(PAYMENT.CHECK_NUMBER, newPayment.checkNumber)
            newRecord.set(PAYMENT.INVOICE_AMOUNT, newPayment.invoiceAmount)
            newRecord.set(PAYMENT.VERSION, 1)
            newPayment.paymentDate?.let {
                newRecord.set(PAYMENT.PAYMENT_DATE, it)
            }
            newPayment.cachingDate?.let {
                newRecord.set(PAYMENT.CACHING_DATE, it)
            }
            newRecord.insert()
            newRecord
        }.into(PaymentDetails::class.java)
    }

    override fun updatePayment(payment: PaymentUpdate): PaymentDetails? {
        return context.transactionResult { transactional ->
            val updatePaymentStatement = DSL.using(transactional).update(PAYMENT)
                .set(PAYMENT.VERSION, PAYMENT.VERSION.plus(1))
                .set(PAYMENT.MODIFIED, LocalDateTime.now())
            payment.invoiceAmount?.let {
                updatePaymentStatement.set(PAYMENT.INVOICE_AMOUNT, it)
            }
            payment.paymentDate?.let {
                updatePaymentStatement.set(PAYMENT.PAYMENT_DATE, it)
            }
            payment.cachingDate?.let {
                updatePaymentStatement.set(PAYMENT.CACHING_DATE, it)
            }
            val recordsAffected = updatePaymentStatement.where(
                identityConditionWithVersionForPayment(payment.customerNumber, payment.checkNumber, payment.version)
            ).execute()
            if (recordsAffected < 1) {
                throw OptimisticLockException("Incorrect version was used: ${payment.version}")
            }
            logger.info("Payment: ${payment.checkNumber} for customer ${payment.customerNumber} was updated")
            getPaymentRecordByCustomerNumberAndCheckNumber(payment.customerNumber, payment.checkNumber)
        }.fetchOneInto(PaymentDetails::class.java)
    }

    override fun removePayment(payment: PaymentDetails): Unit {
        context.transaction { transactional ->
            val affectedRecords = DSL.using(transactional).deleteFrom(PAYMENT)
                .where(
                    identityConditionWithVersionForPayment(payment.customerNumber, payment.checkNumber, payment.version)
                ).execute()
            logger.info(
                "Payment identified by customer {} and check number {} was removed {}",
                payment.customerNumber, payment.checkNumber, affectedRecords == 1
            )
        }
    }

    override fun retrieveAll(): List<PaymentDetails> {
        return context.transactionResult { transactional ->
            DSL.using(transactional)
                .selectFrom(PAYMENT)
                .fetch()
        }.stream()
            .map { it.into(PaymentDetails::class.java) }
            .toList()
    }

    override fun getId(instance: Payment?): PaymentKey {
        return PaymentKey(instance?.customerNumber, instance?.checkNumber)
    }

    private fun identityConditionWithVersionForPayment(
        payment: Long?,
        checkNumber: String?,
        version: Int?
    ): Field<Boolean> {
        return PAYMENT.CUSTOMER_NUMBER.eq(payment)
            .and(PAYMENT.CHECK_NUMBER.eq(checkNumber))
            .and(PAYMENT.VERSION.eq(version))
    }

    private fun getPaymentRecordByCustomerNumberAndCheckNumber(
        customerNumber: Long,
        checkNumber: String
    ) = context.transactionResult { transactional ->
        DSL.using(transactional).selectFrom(PAYMENT)
            .where(
                PAYMENT.CUSTOMER_NUMBER.eq(customerNumber)
                    .and(PAYMENT.CHECK_NUMBER.eq(checkNumber))
            )
    }
}