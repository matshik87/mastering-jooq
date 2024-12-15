package org.packt.jooq.model.orders

import jakarta.persistence.Column

data class PromotionOrderDetails(
    @Column(name = "order_id") val orderId: Long,
    @Column(name = "sum_sale_price") val newPrice: Float
)