package org.packt.jooq.model.product

import java.math.BigDecimal
import java.time.LocalDate

data class NewOrder(
        val orderDate: LocalDate, val requiredDate: LocalDate, val shippedDate: LocalDate?, val status: String,
        val comments: String?, val customerNumber: Long, val amount: BigDecimal
)