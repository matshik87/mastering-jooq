package org.packt.jooq.repository.order

import org.jooq.DSLContext
import org.jooq.Record3
import org.jooq.impl.DAOImpl
import org.jooq.impl.DSL
import org.jooq.impl.DSL.sum
import org.jooq.impl.DSL.`val`
import org.packt.jooq.api.responses.OrderSummary
import org.packt.jooq.model.orders.ext.PageOrder
import org.packt.jooq.model.schema.tables.pojos.Orderdetail
import org.packt.jooq.model.schema.tables.records.OrderdetailRecord
import org.packt.jooq.model.schema.tables.references.ORDERDETAIL
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal

@Repository
class OrderDetailsRepositoryImpl(private val context: DSLContext) :
    DAOImpl<OrderdetailRecord, Orderdetail, Long>(ORDERDETAIL, Orderdetail::class.java, context.configuration()),
    OrderDetailsRepository {
    @Transactional(readOnly = true)
    override fun getAllOrderLinesSummary(): List<OrderSummary> {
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

    @Transactional(readOnly = true)
    override fun getOrdersSummaryUpTo(amount: Int): List<OrderSummary> {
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

    @Transactional(readOnly = true)
    override fun getOrderDetailsForMinimalOrders(): List<Orderdetail> {
        return context.selectFrom(ORDERDETAIL)
            .orderBy(ORDERDETAIL.QUANTITY_ORDERED)
            .limit(DSL.field(DSL.select(DSL.min(ORDERDETAIL.QUANTITY_ORDERED)).from(ORDERDETAIL)))
            .fetchInto(Orderdetail::class.java)
    }

    override fun pageByOrderIdProductIdAndQuantity(page: PageOrder): List<Orderdetail> {
        return context.transactionResult { transactional ->
            DSL.using(transactional).selectFrom(ORDERDETAIL)
                .orderBy(ORDERDETAIL.ORDER_ID, ORDERDETAIL.PRODUCT_ID.desc(), ORDERDETAIL.QUANTITY_ORDERED.desc())
                .seek(page.orderId, page.productId, page.quantity)
                .limit(page.size)
                .fetch()
        }.into(Orderdetail::class.java)
    }

    override fun infiniteScrollOver(orderDetailId: Long, size: Int): List<Orderdetail> {
        return context.transactionResult { transactional ->
            DSL.using(transactional).selectFrom(ORDERDETAIL)
                .orderBy(ORDERDETAIL.ORDERDETAIL_ID)
                .seek(orderDetailId)
                .limit(size)
                .fetch()
        }.into(Orderdetail::class.java)
    }

    private fun mapRecordToObject(it: Record3<Int?, BigDecimal, BigDecimal>) =
        OrderSummary(it.value1()!!.toInt(), it.value2().toInt(), it.value3())

    override fun getId(instance: Orderdetail?): Long? = instance?.orderdetailId
}
