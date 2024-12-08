package org.packt.jooq.repository.order

import org.packt.jooq.api.queries.OrderByDateRequest
import org.packt.jooq.api.responses.CustomerWithOrderDate
import org.packt.jooq.model.office.OrderEntity
import org.packt.jooq.model.orders.DatedOrders
import org.packt.jooq.model.orders.RankedOrderDate
import org.packt.jooq.model.orders.ext.WindowedOrderSummary
import org.packt.jooq.model.product.NewOrder
import org.packt.jooq.model.schema.tables.pojos.Order

interface OrdersRepository {
    fun findAllInEntity(): List<OrderEntity>
    fun getOrdersByRequiredDateRange(query: OrderByDateRequest): List<OrderEntity>?

    fun getCustomersWithOrderName(): List<CustomerWithOrderDate>?
    fun addOrder(newOrder: NewOrder): Order?
    fun groupByCustomerNumber(): Map<Long?, List<Order>>
    fun getPeriodsPerStatus(): List<WindowedOrderSummary>
    fun orderRanked(): List<RankedOrderDate>
    fun datesInBothDirections(): List<DatedOrders>
    fun getOrderReport(): Unit
}