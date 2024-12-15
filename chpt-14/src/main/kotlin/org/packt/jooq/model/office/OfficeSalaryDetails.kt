package org.packt.jooq.model.office

import jakarta.persistence.Column
import java.math.BigDecimal

data class OfficeSalaryDetails(
    @Column(name = "avg_salary_per_office") val officeAverageSalary: BigDecimal,
    @Column(name = "min_salary") val minSalary: Int,
    @Column(name = "max_salary") val maxSalary: Int,
    @Column(name = "office_code") val officeCode: String
)