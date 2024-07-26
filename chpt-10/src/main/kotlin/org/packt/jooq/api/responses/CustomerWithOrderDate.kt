package org.packt.jooq.api.responses

import java.time.LocalDate

data class CustomerWithOrderDate(val customerName: String, val orderDate: LocalDate)