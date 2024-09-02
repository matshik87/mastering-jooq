package org.packt.jooq.model.department.department

import jakarta.persistence.Column
import java.math.BigDecimal

data class Department2(
    @Column(name = "department_id") val departmentId: Long?,
    @Column(name = "name") val departmentName: String,
    @Column(name = "budget_if") val budgetIf: BigDecimal,
    @Column(name = "budget_is") val budgetIs: BigDecimal
) {
}