package org.packt.jooq.model.orders.ext

import jakarta.persistence.Column
import java.math.BigDecimal

data class OrderDetails(
    @Column(name = "orderdetail_id") val id: Long?,
    @Column(name = "order_id") val orderId: Long?,
    @Column(name = "product_id") val productId: Long?,
    @Column(name = "quantity_ordered") val ordered: Int?,
    @Column(name = "price_each") val itemPrice: BigDecimal?,
    @Column(name = "order_line_number") val orderLineNumber: Int?
)