package org.packt.jooq.repository.order

import org.jooq.DSLContext
import org.jooq.impl.DAOImpl
import org.jooq.impl.DSL
import org.packt.jooq.api.queries.OrderByDateRequest
import org.packt.jooq.api.responses.CustomerWithOrderDate
import org.packt.jooq.model.office.OrderEntity
import org.packt.jooq.model.orders.DatedOrders
import org.packt.jooq.model.orders.RankedOrderDate
import org.packt.jooq.model.orders.ext.WindowedOrderSummary
import org.packt.jooq.model.product.NewOrder
import org.packt.jooq.model.schema.tables.Order.Companion.ORDER
import org.packt.jooq.model.schema.tables.pojos.Order
import org.packt.jooq.model.schema.tables.records.OrderRecord
import org.packt.jooq.model.schema.tables.references.CUSTOMER
import org.packt.jooq.repository.transaction.TransactionsRepositoryImpl
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional

@Repository
class OrdersRepositoryImpl(
    private var context: DSLContext,
    private val transactionsRepositoryImpl: TransactionsRepositoryImpl
) :
    DAOImpl<OrderRecord, Order, Long>(ORDER, Order::class.java, context.configuration()),
    OrdersRepository {
    private fun getTableReference() = ORDER

    @Transactional(readOnly = true)
    override fun findAllInEntity(): List<OrderEntity> {
        return context.selectFrom(getTableReference()).fetchInto(OrderEntity::class.java)
    }

    @Transactional(readOnly = true)
    override fun getOrdersByRequiredDateRange(query: OrderByDateRequest): List<OrderEntity>? {
        val condition = getTableReference().REQUIRED_DATE.between(query.fromDate, query.toDate)
        return context.selectFrom(getTableReference())
            .where(condition)
            .fetchInto(OrderEntity::class.java)
    }

    @Transactional(readOnly = true)
    override fun getCustomersWithOrderName(): List<CustomerWithOrderDate>? {
        return context.select(CUSTOMER.CUSTOMER_NAME, ORDER.ORDER_DATE)
            .from(ORDER)
            .leftJoin(CUSTOMER).using(CUSTOMER.CUSTOMER_NUMBER)
            .orderBy(ORDER.ORDER_DATE.desc())
            .fetchInto(CustomerWithOrderDate::class.java)
    }

    @Transactional
    override fun addOrder(newOrder: NewOrder): Order? {
        return context.insertInto(ORDER)
            .columns(
                ORDER.ORDER_DATE, ORDER.REQUIRED_DATE, ORDER.SHIPPED_DATE, ORDER.STATUS, ORDER.COMMENTS,
                ORDER.CUSTOMER_NUMBER, ORDER.AMOUNT
            )
            .values(
                DSL.row(
                    newOrder.orderDate, newOrder.requiredDate, newOrder.shippedDate, newOrder.status,
                    newOrder.comments, newOrder.customerNumber, newOrder.amount
                )
            )
            .returning()
            .fetchOneInto(Order::class.java)
    }

    @Transactional(readOnly = true)
    override fun groupByCustomerNumber(): Map<Long?, List<Order>> {
        return context.selectFrom(ORDER)
            .fetchGroups(ORDER.CUSTOMER_NUMBER, Order::class.java)
    }

    override fun getPeriodsPerStatus(): List<WindowedOrderSummary> {
        return context.transactionResult { transactional ->
            val table = DSL.select(
                ORDER.REQUIRED_DATE.`as`("rdate"),
                ORDER.STATUS.`as`("status"),
                DSL.rowNumber().over().orderBy(ORDER.REQUIRED_DATE)
                    .minus(DSL.rowNumber().over().partitionBy(ORDER.STATUS).orderBy(ORDER.REQUIRED_DATE))
                    .`as`("cluster_nr")
            ).from(ORDER)
                .asTable("t")

            DSL.using(transactional)
                .select(
                    DSL.min(table.field("rdate")).`as`("cluster_start"),
                    DSL.max(table.field("rdate")).`as`("cluster_end"),
                    DSL.min(table.field("status")).`as`("cluster_score")
                )
                .from(
                    table
                ).groupBy(table.field("cluster_nr"))
                .orderBy(1)
                .fetch()
        }.into(WindowedOrderSummary::class.java)
    }

    override fun orderRanked(): List<RankedOrderDate> {
        return context.transactionResult { transactional ->
            DSL.using(transactional)
                .select(
                    ORDER.ORDER_ID,
                    ORDER.CUSTOMER_NUMBER,
                    ORDER.ORDER_DATE,
                    DSL.rank().over().orderBy(DSL.year(ORDER.ORDER_DATE), DSL.month(ORDER.ORDER_DATE)).`as`("rank")
                )
                .from(ORDER)
                .fetch()
        }.into(RankedOrderDate::class.java)
    }

    override fun datesInBothDirections(): List<DatedOrders> {
        return context.transactionResult { transactional ->
            DSL.using(transactional)
                .select(
                    ORDER.ORDER_ID,
                    ORDER.STATUS,
                    ORDER.ORDER_DATE,
                    DSL.lead(ORDER.ORDER_DATE).over().orderBy(ORDER.ORDER_DATE).`as`("next_date"),
                    DSL.lag(ORDER.ORDER_DATE).over().orderBy(ORDER.ORDER_DATE).`as`("prev_date")
                )
                .from(ORDER)
                .fetch()
        }.into(
            DatedOrders::class.java
        )
    }

    override fun getId(instance: Order?): Long? = instance?.orderId
}