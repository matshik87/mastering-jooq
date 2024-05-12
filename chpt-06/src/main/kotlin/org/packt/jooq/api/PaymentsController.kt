package org.packt.jooq.api

import org.packt.jooq.api.responses.InvoiceToDate
import org.packt.jooq.api.responses.PaymentAmountWithDate
import org.packt.jooq.repository.payment.PaymentRepository
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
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
}