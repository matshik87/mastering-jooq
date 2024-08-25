package org.packt.jooq.model.orders.ext

data class PageOrder(val orderId: Long, val productId: Long, val quantity: Int, val size: Int)
