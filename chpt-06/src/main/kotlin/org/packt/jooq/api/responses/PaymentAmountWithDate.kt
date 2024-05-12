package org.packt.jooq.api.responses

import java.math.BigDecimal
import java.time.LocalDate

class PaymentAmountWithDate(val amount: BigDecimal?, val date: LocalDate) {
}