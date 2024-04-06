package org.packt.jooq.repository

import org.jooq.DSLContext
import org.jooq.impl.DSL
import org.packt.jooq.api.responses.EmployeeDetailsSalary
import org.packt.jooq.model.schema.tables.references.EMPLOYEE
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional

@Transactional(readOnly = true)
@Repository
class EmployeeRepository(private val context: DSLContext) {
    fun getTitleByEmployeeId(officeCode: String): List<org.packt.jooq.model.office.Employee> {
        return context.select(EMPLOYEE.JOB_TITLE)
                .from(EMPLOYEE)
                .where(EMPLOYEE.OFFICE_CODE.eq(officeCode))
                .fetchInto(org.packt.jooq.model.office.Employee::class.java)
    }

    fun getEmployeesUpToSalary(salary: Int): List<EmployeeDetailsSalary> {
        val salaryParam = DSL.`val`(salary)
        return context.select(EMPLOYEE.FIRST_NAME, EMPLOYEE.LAST_NAME, salaryParam.`as`("expected"), EMPLOYEE.SALARY)
                .from(EMPLOYEE)
                .where(EMPLOYEE.SALARY.le(salaryParam))
                .map { EmployeeDetailsSalary(it.value1(), it.value2(), it.value3(), it.value4()) }
                .toList()
    }
}