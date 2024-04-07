package org.packt.jooq.repository

import org.jooq.DSLContext
import org.jooq.Record3
import org.jooq.impl.DSL.sum
import org.jooq.impl.DSL.`val`
import org.packt.jooq.api.responses.OrderSummary
import org.packt.jooq.model.schema.tables.references.ORDERDETAIL
import org.springframework.stereotype.Repository
import java.math.BigDecimal

@Repository
class OrderDetailsRepository(private val context: DSLContext) {
    fun getAllOrderLinesSummary(): List<OrderSummary> {
        return context.select(
                ORDERDETAIL.ORDER_LINE_NUMBER.`as`("orderLineNumber"),
                sum(ORDERDETAIL.QUANTITY_ORDERED).`as`("itemsCount"),
                sum(ORDERDETAIL.QUANTITY_ORDERED.mul(ORDERDETAIL.PRICE_EACH)).`as`("total")
        ).from(ORDERDETAIL)
                .groupBy(ORDERDETAIL.ORDER_LINE_NUMBER)
                .orderBy(ORDERDETAIL.ORDER_LINE_NUMBER)
                .map {
                    mapRecordToObject(it)
                }
    }

    fun getOrdersSummaryUpTo(amount: Int): List<OrderSummary> {
        return context.select(
                ORDERDETAIL.ORDER_LINE_NUMBER.`as`("orderLineNumber"),
                sum(ORDERDETAIL.QUANTITY_ORDERED).`as`("itemsCount"),
                sum(ORDERDETAIL.QUANTITY_ORDERED.mul(ORDERDETAIL.PRICE_EACH)).`as`("total")
        ).from(ORDERDETAIL)
                .where(ORDERDETAIL.QUANTITY_ORDERED.le(`val`(amount)))
                .groupBy(ORDERDETAIL.ORDER_LINE_NUMBER)
                .orderBy(ORDERDETAIL.ORDER_LINE_NUMBER)
                .fetch {
                    mapRecordToObject(it)
                }
    }

    private fun mapRecordToObject(it: Record3<Int?, BigDecimal, BigDecimal>) =
            OrderSummary(it.value1()!!.toInt(), it.value2().toInt(), it.value3())
}
