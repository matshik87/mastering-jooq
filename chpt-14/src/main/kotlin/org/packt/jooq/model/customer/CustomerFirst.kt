package org.packt.jooq.model.customer

import java.time.YearMonth

data class CustomerFirst(val customerNumber: Long?, val customerName: String?, val firstBuyDate: YearMonth?)