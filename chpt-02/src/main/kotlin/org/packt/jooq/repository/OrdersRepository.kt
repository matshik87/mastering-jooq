package org.packt.jooq.repository

import org.jooq.DSLContext
import org.packt.jooq.model.office.Order
import org.packt.jooq.model.schema.tables.Order.Companion.ORDER
import org.springframework.stereotype.Repository

@Repository
class OrdersRepository(private var context: DSLContext) {
    fun findAll(): List<Order> {
        return context.selectFrom(ORDER).fetchInto(Order::class.java)
    }
}