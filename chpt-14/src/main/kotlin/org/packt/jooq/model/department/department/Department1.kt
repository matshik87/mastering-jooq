package org.packt.jooq.model.department.department

import jakarta.persistence.Column

data class Department1(
    @Column(name = "department_id") val departmentId: Long?,
    @Column(name = "name") val departmentName: String?,
    @Column(name = "phone") val departmentPhone: String?,
    @Column(name = "officeCode") val officeCode: String?,
    @Column(name = "income_deduction") val incomeDeduction: Double?,
    @Column(name = "expenses_deduction") val expensesDeduction: Double?,
    @Column(name = "fill_forecast_profit") val forecastProfit: Double?
) {
}