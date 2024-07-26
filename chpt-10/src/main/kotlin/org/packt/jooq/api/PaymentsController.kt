package org.packt.jooq.api

import org.packt.jooq.api.responses.InvoiceToDate
import org.packt.jooq.api.responses.PaymentAmountWithDate
import org.packt.jooq.model.payment.NewPayment
import org.packt.jooq.model.payment.PaymentDetails
import org.packt.jooq.model.payment.PaymentUpdate
import org.packt.jooq.repository.payment.PaymentRepository
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

@RestController
@RequestMapping("/payments")
class PaymentsController(val repository: PaymentRepository) {
    @GetMapping("/{customerNumber}")
    fun getAllCustomersByOrderDate(@PathVariable customerNumber: Long): ResponseEntity<List<InvoiceToDate>> {
        return ResponseEntity.ok(repository.getPaymentsForCustomer2(customerNumber))
    }

    @GetMapping("/byDate/{date}")
    fun getAllCustomersByOrderDate(@PathVariable date: LocalDate): ResponseEntity<List<PaymentAmountWithDate>> {
        return ResponseEntity.ok(repository.getPaymentsByDate(date))
    }

    @GetMapping("/amounts/{dateTime}")
    fun getValuesForDateTime(@PathVariable dateTime: LocalDateTime): ResponseEntity<List<BigDecimal?>> {
        return ResponseEntity.ok(repository.getInvoicesForDate(dateTime))
    }

    @GetMapping("/customer/{customerNumber}/checkNumber/{checkNumber}")
    fun getPaymentByCustomerNumberAndCheckNumber(
        @PathVariable customerNumber: Long,
        @PathVariable checkNumber: String
    ): ResponseEntity<PaymentDetails> {
        return ResponseEntity.ok(repository.getSinglePaymentDetails(customerNumber, checkNumber))
    }

    @PostMapping
    fun createNewPayment(@RequestBody newPayment: NewPayment): ResponseEntity<PaymentDetails> {
        return ResponseEntity.ok(repository.createNewPayment(newPayment))
    }

    @PutMapping
    fun updatePayment(@RequestBody payment: PaymentUpdate): ResponseEntity<PaymentDetails> {
        return ResponseEntity.ok(repository.updatePayment(payment))
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun removePayment(@RequestBody payment: PaymentDetails): Unit {
        repository.removePayment(payment)
    }

    @GetMapping
    fun retrieveAll(): ResponseEntity<List<PaymentDetails>> {
        return ResponseEntity.ok(repository.retrieveAll())
    }
}