package org.packt.jooq.repository.order

import org.packt.jooq.api.responses.OrderSummary
import org.packt.jooq.model.orders.DetailedOrderDetailsByOrder
import org.packt.jooq.model.orders.PromotionOrderDetails
import org.packt.jooq.model.orders.ext.OrderDetailsInfo
import org.packt.jooq.model.orders.ext.PageOrder
import org.packt.jooq.model.schema.tables.pojos.Orderdetail

interface OrderDetailsRepository {
    fun getAllOrderLinesSummary(): List<OrderSummary>
    fun getOrdersSummaryUpTo(amount: Int): List<OrderSummary>
    fun getOrderDetailsForMinimalOrders(): List<Orderdetail>
    fun pageByOrderIdProductIdAndQuantity(page: PageOrder): List<Orderdetail>
    fun infiniteScrollOver(orderDetailId: Long, size: Int): List<Orderdetail>
    fun pageResultsByInfo(orderDetailsInfo: OrderDetailsInfo): List<Orderdetail>
    fun getOrderDetailsWithAvgForPrevious3Items(orderId: Long): List<DetailedOrderDetailsByOrder>
    fun derivedTable(): Unit
    fun derivedTable2()
    fun updateFictionalOrderPrices(): Unit
    fun getNewPriceListForPromotion(fraction: Float): List<PromotionOrderDetails>
}
