package org.packt.jooq.model.customer

import java.time.YearMonth

data class CustomerShort(val customerNumber: Long?, val customerName: String, val contactFirstName: String,
                         val contactLastName: String, val phone: String, val firstBuyDate: YearMonth?)