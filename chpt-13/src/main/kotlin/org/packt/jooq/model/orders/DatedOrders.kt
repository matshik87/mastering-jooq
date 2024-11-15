package org.packt.jooq.model.orders

import jakarta.persistence.Column
import java.time.LocalDate

data class DatedOrders(
    @Column(name = "order_id") val id: Long,
    @Column(name = "status") val status: String,
    @Column(name = "order_date") val orderDate: LocalDate,
    @Column(name = "next_date") val nextDate: LocalDate?,
    @Column(name = "prev_date") val previousDate: LocalDate?
)