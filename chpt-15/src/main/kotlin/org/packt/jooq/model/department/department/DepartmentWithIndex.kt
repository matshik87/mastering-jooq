package org.packt.jooq.model.department.department

import jakarta.persistence.Column
import java.math.BigDecimal

data class DepartmentWithIndex(
    @Column(name = "name") val departmentName: String,
    @Column(name = "office_code") val office: String,
    @Column(name = "local_budget") val officeBudget: BigDecimal?,
    @Column(name = "financial_index") val financialIndex: BigDecimal?,
    @Column(name = "department_description") val description: String,
    @Column(name = "budget_status") val budgetStatus: String
)