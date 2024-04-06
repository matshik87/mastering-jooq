package org.packt.jooq.api.responses

import java.time.LocalDate

data class InvoiceToDate(
        val invoiceAmount: String,
        val cachingDate: LocalDate
)
