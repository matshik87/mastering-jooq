package org.packt.jooq.api.responses

import java.math.BigDecimal

data class ProductWithPrice(val buyPrice: BigDecimal, val description: String)
