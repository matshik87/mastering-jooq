package org.packt.jooq.repository.employee

import org.jooq.DSLContext
import org.jooq.impl.DAOImpl
import org.jooq.impl.DSL
import org.packt.jooq.api.responses.EmployeeDetailsSalary
import org.packt.jooq.model.schema.tables.pojos.Employee
import org.packt.jooq.model.schema.tables.records.EmployeeRecord
import org.packt.jooq.model.schema.tables.references.EMPLOYEE
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal

@Transactional(readOnly = true)
@Repository
class EmployeeRepositoryImpl(private val context: DSLContext) :
        DAOImpl<EmployeeRecord, Employee, Long>(EMPLOYEE, Employee::class.java, context.configuration()),
        EmployeeRepository {
    override fun getTitleByEmployeeId(officeCode: String): List<org.packt.jooq.model.office.Employee> {
        return context.select(EMPLOYEE.JOB_TITLE)
                .from(EMPLOYEE)
                .where(EMPLOYEE.OFFICE_CODE.eq(officeCode))
                .fetchInto(org.packt.jooq.model.office.Employee::class.java)
    }

    override fun getEmployeesUpToSalary(salary: Int): List<EmployeeDetailsSalary> {
        val salaryParam = DSL.`val`(salary)
        return context.select(EMPLOYEE.FIRST_NAME, EMPLOYEE.LAST_NAME, salaryParam.`as`("expected"), EMPLOYEE.SALARY)
                .from(EMPLOYEE)
                .where(EMPLOYEE.SALARY.le(salaryParam))
                .map { EmployeeDetailsSalary(it.value1(), it.value2(), it.value3(), it.value4()) }
                .toList()
    }

    override fun getEmployees(perPage: Int): List<Employee> {
        val limit = 5
        val offset = limit * perPage
        return context.selectFrom(EMPLOYEE)
                .limit(offset, limit)
                .fetchInto(Employee::class.java)
    }

    override fun getEmployeesWithSalaryGreaterThanAverage(): List<Employee> {
        return context.select(EMPLOYEE)
                .from(EMPLOYEE)
                .where(EMPLOYEE.SALARY.coerce(BigDecimal::class.java).ge(DSL.select(DSL.avg(EMPLOYEE.SALARY).plus(25000)).from(EMPLOYEE)))
                .fetchInto(Employee::class.java)
    }

    override fun getId(instance: Employee?): Long? = instance?.employeeNumber
}