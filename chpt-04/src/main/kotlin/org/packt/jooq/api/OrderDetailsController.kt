package org.packt.jooq.api

import org.packt.jooq.api.responses.OrderSummary
import org.packt.jooq.repository.order.OrderDetailsRepository
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/orderdetails")
class OrderDetailsController(val repository: OrderDetailsRepository) {
    @GetMapping("/summary")
    fun getOrdersSummary(): ResponseEntity<List<OrderSummary>> {
        return ResponseEntity.ok(repository.getAllOrderLinesSummary())
    }

    @GetMapping("/summary/{amount}")
    fun getOrdersSummary(@PathVariable amount: Int): ResponseEntity<List<OrderSummary>> {
        return ResponseEntity.ok(repository.getOrdersSummaryUpTo(amount))
    }
}