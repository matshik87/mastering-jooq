package org.packt.jooq.repository.order

import org.jooq.DSLContext
import org.jooq.Record3
import org.jooq.impl.DAOImpl
import org.jooq.impl.DSL
import org.jooq.impl.DSL.sum
import org.jooq.impl.DSL.`val`
import org.packt.jooq.api.responses.OrderSummary
import org.packt.jooq.model.orders.DetailedOrderDetailsByOrder
import org.packt.jooq.model.orders.PromotionOrderDetails
import org.packt.jooq.model.orders.ext.OrderDetailsInfo
import org.packt.jooq.model.orders.ext.PageOrder
import org.packt.jooq.model.schema.routines.references.salePrice
import org.packt.jooq.model.schema.tables.pojos.Orderdetail
import org.packt.jooq.model.schema.tables.records.OrderdetailRecord
import org.packt.jooq.model.schema.tables.references.ORDERDETAIL
import org.packt.jooq.model.schema.tables.references.PRODUCT
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal

@Repository
class OrderDetailsRepositoryImpl(private val context: DSLContext) :
    DAOImpl<OrderdetailRecord, Orderdetail, Long>(ORDERDETAIL, Orderdetail::class.java, context.configuration()),
    OrderDetailsRepository {
    companion object {
        val PriceRange = BigDecimal.valueOf(50)
        const val QuantityRange = 25
    }

    private val logger: Logger = LoggerFactory.getLogger(this::class.java)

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

    override fun pageResultsByInfo(orderDetailsInfo: OrderDetailsInfo): List<Orderdetail> {
        return context.transactionResult { transactiona ->
            val selectQuery = DSL.using(transactiona).selectFrom(ORDERDETAIL)
                .orderBy(ORDERDETAIL.ORDERDETAIL_ID)
                .seek(orderDetailsInfo.detailOrderId)
                .limit(orderDetailsInfo.size)
                .query

            orderDetailsInfo.quantity?.let {
                selectQuery.addConditions(
                    ORDERDETAIL.QUANTITY_ORDERED.between(
                        it - QuantityRange,
                        it
                    )
                )
            }
            orderDetailsInfo.unitPrice?.let {
                selectQuery.addConditions(
                    ORDERDETAIL.PRICE_EACH.between(
                        it.minus(PriceRange),
                        it
                    )
                )
            }

            selectQuery.fetch()
        }.into(Orderdetail::class.java)
    }

    private fun mapRecordToObject(it: Record3<Int?, BigDecimal, BigDecimal>) =
        OrderSummary(it.value1()!!.toInt(), it.value2().toInt(), it.value3())

    override fun getOrderDetailsWithAvgForPrevious3Items(orderId: Long): List<DetailedOrderDetailsByOrder> {
        return context.transactionResult { transactional ->
            DSL.using(transactional).select(
                ORDERDETAIL.ORDER_ID,
                ORDERDETAIL.PRODUCT_ID,
                ORDERDETAIL.ORDER_LINE_NUMBER,
                ORDERDETAIL.QUANTITY_ORDERED,
                ORDERDETAIL.PRICE_EACH,
                DSL.avg(ORDERDETAIL.PRICE_EACH).over().partitionBy(ORDERDETAIL.ORDER_ID)
                    .orderBy(ORDERDETAIL.PRICE_EACH).rowsBetweenPreceding(2).andCurrentRow()
                    .`as`("avg_prec_3_prices")
            ).from(ORDERDETAIL)
                .where(ORDERDETAIL.ORDER_ID.eq(orderId))
                .fetch()
        }.into(DetailedOrderDetailsByOrder::class.java)
    }

    override fun derivedTable(): Unit {
        context.transaction { transactional ->
            val derivedTable = DSL.select(ORDERDETAIL.PRODUCT_ID, ORDERDETAIL.PRICE_EACH)
                .from(ORDERDETAIL)
                .where(ORDERDETAIL.QUANTITY_ORDERED.eq(50)).asTable("sth")
            DSL.using(transactional).select()
                .from(derivedTable)
                .innerJoin(PRODUCT)
                .on(derivedTable.field(ORDERDETAIL.PRICE_EACH)?.eq(PRODUCT.BUY_PRICE))
                .fetch()
                .forEach { logger.info("Result: {}", it) }
        }
    }

    override fun derivedTable2(): Unit {
        context.transaction { transactional ->
            val avgPrice = DSL.avg(ORDERDETAIL.PRICE_EACH).`as`("avg")
            val ord = ORDERDETAIL.ORDER_ID.`as`("ord")
            val derivedTable = DSL.select(avgPrice, ord).from(ORDERDETAIL)
                .groupBy(ORDERDETAIL.ORDER_ID).asTable("t")
            DSL.using(transactional)
                .select(
                    ORDERDETAIL.ORDER_ID,
                    ORDERDETAIL.ORDERDETAIL_ID,
                    ORDERDETAIL.PRODUCT_ID,
                    ORDERDETAIL.PRICE_EACH
                )
                .from(ORDERDETAIL, derivedTable)
                .where(ORDERDETAIL.ORDER_ID.eq(ord).and(ORDERDETAIL.PRICE_EACH.lt(avgPrice)))
                .orderBy(ORDERDETAIL.ORDER_ID)
                .fetch()
                .forEach { logger.info("Result: {}", it) }
        }
    }

    //i dont know why, but i give up
    override fun updateFictionalOrderPrices(): Unit {
        context.transaction { transactional ->
            val tmpTable = "tmp_product"
            val tmpTableTable = DSL.table(DSL.name(tmpTable))
            val using = DSL.using(transactional)
            using.createTableIfNotExists(tmpTable).`as`(DSL.select().from(PRODUCT)).withData()
                .execute()

            val supportiveTable = "product_cte"
            val cteProductId = "product_di"
            val maxPrice = "max_buy_price"
            val tmpSupportiveTable = DSL.table(DSL.name(supportiveTable))
//            DSL.using(transactional)
//                .with(supportiveTable, cteProductId, maxPrice)
//                .`as`(
//                    DSL.select(ORDERDETAIL.PRODUCT_ID, DSL.max(ORDERDETAIL.PRICE_EACH))
//                        .from(ORDERDETAIL)
//                        .groupBy(ORDERDETAIL.PRODUCT_ID)
//                ).update(tmpTableTable)
//                .set(
//                    tmpTableTable.field("buy_price", BigDecimal::class.java),
//                    DSL.select(tmpSupportiveTable.field(maxPrice, BigDecimal::class.java))
//                        .from(tmpSupportiveTable)
//                        .where(
//                            tmpSupportiveTable.field(cteProductId, Long::class.java)
//                                ?.eq(DSL.field("product_id", Long::class.java))
//                        )
//                ).execute()
            using
                .with(tmpSupportiveTable.name, cteProductId, maxPrice)
                .`as`(
                    DSL.select(ORDERDETAIL.PRODUCT_ID, DSL.max(ORDERDETAIL.PRICE_EACH))
                        .from(ORDERDETAIL)
                        .groupBy(ORDERDETAIL.PRODUCT_ID)
                ).update(tmpTableTable)
                .set(
                    DSL.field("buy_price", BigDecimal::class.java),
                    tmpSupportiveTable.field(maxPrice, BigDecimal::class.java)
                ).where(
                    tmpSupportiveTable.field(cteProductId, Long::class.java)
                        ?.eq(DSL.field("product_id", Long::class.java))
                ).execute()

            using.selectFrom(tmpTableTable).fetch()
            using.dropTableIfExists(tmpTableTable).execute()
        }
    }

    override fun getNewPriceListForPromotion(fraction: Float): List<PromotionOrderDetails> {
        return context.transactionResult { transactional ->
            DSL.using(transactional).select(
                ORDERDETAIL.ORDER_ID,
                DSL.coalesce(
                    sum(
                        salePrice(
                            ORDERDETAIL.QUANTITY_ORDERED, ORDERDETAIL.PRICE_EACH.coerce(Float::class.java),
                            DSL.`value`(fraction)
                        )
                    ), Float.NaN
                ).`as`("sum_sale_price")
            ).from(ORDERDETAIL)
                .groupBy(ORDERDETAIL.ORDER_ID)
                .orderBy(DSL.field(DSL.name("sum_sale_price")).desc())
                .fetch()
        }.into(PromotionOrderDetails::class.java)
    }

    override fun getId(instance: Orderdetail?): Long? = instance?.orderdetailId
}
