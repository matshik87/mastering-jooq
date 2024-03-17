package org.packt.jooq.api.queries

import java.time.LocalDate

data class OrderByDateRequest(val fromDate: LocalDate, val toDate: LocalDate)