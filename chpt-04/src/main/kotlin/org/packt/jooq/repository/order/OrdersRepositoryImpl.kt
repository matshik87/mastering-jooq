package org.packt.jooq.repository.order

import org.jooq.DSLContext
import org.jooq.impl.DAOImpl
import org.packt.jooq.api.queries.OrderByDateRequest
import org.packt.jooq.api.responses.CustomerWithOrderDate
import org.packt.jooq.model.office.OrderEntity
import org.packt.jooq.model.schema.tables.Order.Companion.ORDER
import org.packt.jooq.model.schema.tables.pojos.Order
import org.packt.jooq.model.schema.tables.records.OrderRecord
import org.packt.jooq.model.schema.tables.references.CUSTOMER
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional

@Transactional(readOnly = true)
@Repository
class OrdersRepositoryImpl(private var context: DSLContext) :
        DAOImpl<OrderRecord, Order, Long>(ORDER, Order::class.java, context.configuration()),
        OrdersRepository
{
    private fun getTableReference() = ORDER

    override fun findAllInEntity(): List<OrderEntity> {
        return context.selectFrom(getTableReference()).fetchInto(OrderEntity::class.java)
    }

    override fun getOrdersByRequiredDateRange(query: OrderByDateRequest): List<OrderEntity>? {
        val condition = getTableReference().REQUIRED_DATE.between(query.fromDate, query.toDate)
        return context.selectFrom(getTableReference())
                .where(condition)
                .fetchInto(OrderEntity::class.java)
    }

    override fun getCustomersWithOrderName(): List<CustomerWithOrderDate>? {
        return context.select(CUSTOMER.CUSTOMER_NAME, ORDER.ORDER_DATE)
                .from(ORDER)
                .leftJoin(CUSTOMER).using(CUSTOMER.CUSTOMER_NUMBER)
                .orderBy(ORDER.ORDER_DATE.desc())
                .fetchInto(CustomerWithOrderDate::class.java)
    }

    override fun getId(instance: Order?): Long? = instance?.orderId
}