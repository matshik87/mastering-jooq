package org.packt.jooq.repository

import org.jooq.DSLContext
import org.packt.jooq.api.queries.OrderByDateRequest
import org.packt.jooq.model.office.OrderEntity
import org.packt.jooq.model.schema.tables.Order.Companion.ORDER
import org.springframework.stereotype.Repository

@Repository
class OrdersRepository(private var context: DSLContext) {
    private fun getTableReference() = ORDER

    fun findAll(): List<OrderEntity> {
        return context.selectFrom(getTableReference()).fetchInto(OrderEntity::class.java)
    }

    fun getOrdersByRequiredDateRange(query: OrderByDateRequest): List<OrderEntity>? {
        val condition = getTableReference().REQUIRED_DATE.between(query.fromDate, query.toDate)
        return context.selectFrom(getTableReference())
                .where(condition)
                .fetchInto(OrderEntity::class.java)
    }
}