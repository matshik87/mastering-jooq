package org.packt.jooq.api.responses

import java.math.BigDecimal

data class OrderSummary(
        val orderLineNumber: Int,
        val itemsCount: Int,
        val total: BigDecimal
) {
}