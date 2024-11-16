package org.packt.jooq.model.orders

import jakarta.persistence.Column
import java.time.LocalDate

data class RankedOrderDate(
    @Column(name = "order_id") val id: Long,
    @Column(name = "customer_number") val customerNumber: Long,
    @Column(name = "order_date") val date: LocalDate,
    @Column(name = "rank") val rank: Int
)