package org.packt.jooq.model.employee

import java.math.BigDecimal

data class EmployeeWithSales(val firstName: String?, val lastName: String?, val sales: BigDecimal?)
