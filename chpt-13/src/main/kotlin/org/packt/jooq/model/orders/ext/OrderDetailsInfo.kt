package org.packt.jooq.model.orders.ext

import org.packt.jooq.repository.order.OrderDetailsRepositoryImpl
import java.math.BigDecimal

data class OrderDetailsInfo(
    val detailOrderId: Long = 0,
    val size: Int = 10,
    val quantity: Int? = OrderDetailsRepositoryImpl.QuantityRange,
    val unitPrice: BigDecimal? = OrderDetailsRepositoryImpl.PriceRange
)
