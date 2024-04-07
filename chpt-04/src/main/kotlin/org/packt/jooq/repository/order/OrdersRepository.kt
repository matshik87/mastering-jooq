package org.packt.jooq.repository.order

import org.packt.jooq.api.queries.OrderByDateRequest
import org.packt.jooq.api.responses.CustomerWithOrderDate
import org.packt.jooq.model.office.OrderEntity

interface OrdersRepository {
    fun findAllInEntity(): List<OrderEntity>
    fun getOrdersByRequiredDateRange(query: OrderByDateRequest): List<OrderEntity>?

    fun getCustomersWithOrderName(): List<CustomerWithOrderDate>?
}