package org.packt.jooq.repository

import org.jooq.DSLContext
import org.packt.jooq.api.queries.OrderByDateRequest
import org.packt.jooq.api.responses.CustomerWithOrderDate
import org.packt.jooq.model.office.OrderEntity
import org.packt.jooq.model.schema.tables.Order.Companion.ORDER
import org.packt.jooq.model.schema.tables.references.CUSTOMER
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional

@Transactional(readOnly = true)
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

    fun getCustomersWithOrderName(): List<CustomerWithOrderDate>? {
        return context.select(CUSTOMER.CUSTOMER_NAME, ORDER.ORDER_DATE)
                .from(ORDER)
                .leftJoin(CUSTOMER).using(CUSTOMER.CUSTOMER_NUMBER)
                .orderBy(ORDER.ORDER_DATE.desc())
                .fetchInto(CustomerWithOrderDate::class.java)
    }
}