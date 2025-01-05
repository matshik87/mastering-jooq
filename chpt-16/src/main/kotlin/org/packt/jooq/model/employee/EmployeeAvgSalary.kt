package org.packt.jooq.model.employee

import jakarta.persistence.Column
import java.math.BigDecimal

data class EmployeeAvgSalary(
    @Column(name = "first_name") val name: String,
    @Column(name = "last_name") val surname: String,
    @Column(name = "avg_sales") val averageSales: BigDecimal
)