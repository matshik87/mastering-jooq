package org.packt.jooq.model.orders

import jakarta.persistence.Column
import java.math.BigDecimal

data class DetailedOrderDetailsByOrder(
    @Column(name = "order_id") val orderId: Long,
    @Column(name = "product_id") val product: Long,
    @Column(name = "order_line_number") val lineNumber: Int,
    @Column(name = "quantity_ordered") val quantity: Int,
    @Column(name = "price_each") val price: BigDecimal,
    @Column(name = "avg_prec_3_prices") val average: BigDecimal,
)