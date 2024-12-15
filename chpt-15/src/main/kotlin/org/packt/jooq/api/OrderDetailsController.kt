package org.packt.jooq.api

import org.packt.jooq.api.responses.OrderSummary
import org.packt.jooq.model.orders.DetailedOrderDetailsByOrder
import org.packt.jooq.model.orders.PromotionOrderDetails
import org.packt.jooq.model.orders.ext.OrderDetailsInfo
import org.packt.jooq.model.orders.ext.PageOrder
import org.packt.jooq.model.schema.tables.pojos.Orderdetail
import org.packt.jooq.repository.order.OrderDetailsRepository
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/orderdetails")
class OrderDetailsController(val repository: OrderDetailsRepository) {
    @GetMapping("/summary")
    fun getOrdersSummary(): ResponseEntity<List<OrderSummary>> {
        return ResponseEntity.ok(repository.getAllOrderLinesSummary())
    }

    @GetMapping("/summary/{amount}")
    fun getOrdersSummary(@PathVariable amount: Int): ResponseEntity<List<OrderSummary>> {
        return ResponseEntity.ok(repository.getOrdersSummaryUpTo(amount))
    }

    @GetMapping("/minQuantity")
    fun getOrderDetailsForSmallestQuantity(): ResponseEntity<List<Orderdetail>> {
        return ResponseEntity.ok(repository.getOrderDetailsForMinimalOrders())
    }

    @ResponseStatus(HttpStatus.OK)
    @PostMapping("/page")
    fun getOrderDetailsForSmallestQuantity(@RequestBody page: PageOrder): List<Orderdetail> {
        return repository.pageByOrderIdProductIdAndQuantity(page)
    }

    @ResponseStatus(HttpStatus.OK)
    @GetMapping("/page2/{orderDetailId}/{size}")
    fun pageOrderDetails(@PathVariable orderDetailId: Long, @PathVariable size: Int): List<Orderdetail> {
        return repository.infiniteScrollOver(orderDetailId, size)
    }

    @PostMapping("/filter")
    fun pageWithFiltering(@RequestBody orderDetailsInfo: OrderDetailsInfo): List<Orderdetail> {
        return repository.pageResultsByInfo(orderDetailsInfo)
    }

    @GetMapping("order/{orderId}/avg")
    fun getOrderDetailsWithAverage(@PathVariable orderId: Long): List<DetailedOrderDetailsByOrder> =
        repository.getOrderDetailsWithAvgForPrevious3Items(orderId)

    @GetMapping("deriv1")
    fun derivedTable(): Unit = repository.derivedTable()

    @GetMapping("derived2")
    fun derivedTable2(): Unit = repository.derivedTable2()

    @GetMapping("cet")
    fun cet(): Unit = repository.updateFictionalOrderPrices()

    @GetMapping("fractBy/{fraction}")
    fun fracturedPrices(@PathVariable fraction: Float): List<PromotionOrderDetails> =
        repository.getNewPriceListForPromotion(fraction)
}