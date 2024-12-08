package org.packt.jooq.api

import org.packt.jooq.api.queries.OrderByDateRequest
import org.packt.jooq.api.responses.CustomerWithOrderDate
import org.packt.jooq.model.office.OrderEntity
import org.packt.jooq.model.orders.DatedOrders
import org.packt.jooq.model.orders.RankedOrderDate
import org.packt.jooq.model.orders.ext.WindowedOrderSummary
import org.packt.jooq.model.product.NewOrder
import org.packt.jooq.model.schema.tables.pojos.Order
import org.packt.jooq.repository.order.OrdersRepository
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/orders")
class OrdersController(val repository: OrdersRepository) {
    @GetMapping
    fun getAllOrders(): ResponseEntity<List<OrderEntity>> {
        return ResponseEntity.ok(repository.findAllInEntity())
    }

    @GetMapping("/requiredDate")
    fun getOrderByRequiredDate(@RequestBody query: OrderByDateRequest): ResponseEntity<List<OrderEntity>> {
        return ResponseEntity.ok(repository.getOrdersByRequiredDateRange(query))
    }

    @GetMapping("/customerByOrderDate")
    fun getAllCustomersByOrderDate(): ResponseEntity<List<CustomerWithOrderDate>> {
        return ResponseEntity.ok(repository.getCustomersWithOrderName())
    }

    @PostMapping
    fun createOrder(@RequestBody order: NewOrder): ResponseEntity<Order> {
        return ResponseEntity.ok(repository.addOrder(order))
    }

    @GetMapping("/byNumber")
    fun getByCustomerNumber(): ResponseEntity<Map<Long?, List<Order>>> {
        return ResponseEntity.ok(repository.groupByCustomerNumber())
    }

    @GetMapping("/orderedStatuses")
    fun getOrderedStatusesByRequiredDate(): List<WindowedOrderSummary> = repository.getPeriodsPerStatus()

    @GetMapping("/ranked")
    fun rankedOrders(): List<RankedOrderDate> = repository.orderRanked()

    @GetMapping("/betweenDates")
    fun betweenDate(): List<DatedOrders> = repository.datesInBothDirections()

    @GetMapping("/materialized")
    fun getMaterialized(): Unit = repository.getOrderReport()
}