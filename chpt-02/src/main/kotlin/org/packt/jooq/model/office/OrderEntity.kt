package org.packt.jooq.model.office

import java.math.BigDecimal
import java.time.LocalDate

class OrderEntity(
        var orderId: Long?,
        var orderDate: LocalDate?,
        var requiredDate: LocalDate?,
        var shippedDate: LocalDate?,
        var status: String?,
        var comments: String?,
        var customerNumber: Long,
        var amount: BigDecimal
) {
    constructor(orderDate: LocalDate,
                requiredDate: LocalDate,
                status: String,
                customerNumber: Long,
                amount: BigDecimal
    ) : this(null, orderDate, requiredDate, null, status, null, customerNumber, amount) {

    }
}