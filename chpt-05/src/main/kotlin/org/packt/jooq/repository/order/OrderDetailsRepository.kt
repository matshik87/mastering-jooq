package org.packt.jooq.repository.order

import org.packt.jooq.api.responses.OrderSummary

interface OrderDetailsRepository {
    fun getAllOrderLinesSummary(): List<OrderSummary>

    fun getOrdersSummaryUpTo(amount: Int): List<OrderSummary>
}
