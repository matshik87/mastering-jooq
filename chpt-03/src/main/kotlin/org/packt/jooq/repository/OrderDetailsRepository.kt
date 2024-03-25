package org.packt.jooq.repository

import org.jooq.DSLContext
import org.jooq.impl.DSL.sum
import org.jooq.impl.DSL.`val`
import org.packt.jooq.api.responses.OrderSummary
import org.packt.jooq.model.schema.tables.references.ORDERDETAIL
import org.springframework.stereotype.Repository

@Repository
class OrderDetailsRepository(private val context: DSLContext) {
    fun getAllOrderLinesSummary(): MutableList<OrderSummary> {
        return context.select(
                ORDERDETAIL.ORDER_LINE_NUMBER.`as`("orderLineNumber"),
                sum(ORDERDETAIL.QUANTITY_ORDERED).`as`("itemsCount"),
                sum(ORDERDETAIL.QUANTITY_ORDERED.mul(ORDERDETAIL.PRICE_EACH)).`as`("total")
        ).from(ORDERDETAIL)
                .groupBy(ORDERDETAIL.ORDER_LINE_NUMBER)
                .orderBy(ORDERDETAIL.ORDER_LINE_NUMBER)
                .fetchInto(OrderSummary::class.java)
    }

    fun getOrdersSummaryUpTo(amount: Int): MutableList<OrderSummary> {
        return context.select(
                ORDERDETAIL.ORDER_LINE_NUMBER.`as`("orderLineNumber"),
                sum(ORDERDETAIL.QUANTITY_ORDERED).`as`("itemsCount"),
                sum(ORDERDETAIL.QUANTITY_ORDERED.mul(ORDERDETAIL.PRICE_EACH)).`as`("total")
        ).from(ORDERDETAIL)
                .where(ORDERDETAIL.QUANTITY_ORDERED.le(`val`(amount)))
                .groupBy(ORDERDETAIL.ORDER_LINE_NUMBER)
                .orderBy(ORDERDETAIL.ORDER_LINE_NUMBER)
                .fetchInto(OrderSummary::class.java)
    }
}