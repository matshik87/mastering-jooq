package org.packt.jooq.model.orders.ext

import jakarta.persistence.Column
import java.time.LocalDate

data class WindowedOrderSummary(
    @Column(name = "cluster_start") val start: LocalDate,
    @Column(name = "cluster_end") val end: LocalDate,
    @Column(name = "cluster_score") val status: String
)
