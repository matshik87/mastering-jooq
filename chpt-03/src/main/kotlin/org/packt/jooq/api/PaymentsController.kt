package org.packt.jooq.api

import org.packt.jooq.api.responses.InvoiceToDate
import org.packt.jooq.repository.PaymentRepository
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/payments")
class PaymentsController(val repository: PaymentRepository) {
    @GetMapping("/{customerNumber}")
    fun getAllCustomersByOrderDate(@PathVariable customerNumber: Long): ResponseEntity<List<InvoiceToDate>> {
        return ResponseEntity.ok(repository.getPaymentsForCustomer2(customerNumber))
    }
}