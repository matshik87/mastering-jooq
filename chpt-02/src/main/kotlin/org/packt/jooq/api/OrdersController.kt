package org.packt.jooq.api

import org.packt.jooq.model.office.Order
import org.packt.jooq.repository.OrdersRepository
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/orders")
class OrdersController(val repository: OrdersRepository) {
    @GetMapping
    fun getAllOrders(): ResponseEntity<List<Order>> {
        return ResponseEntity.ok(repository.findAll())
    }
}