package org.packt.jooq.model.customer

import java.math.BigDecimal

data class PhoneToCreditLimit(val phoneNumber: String?, val creditLimit: BigDecimal?)
