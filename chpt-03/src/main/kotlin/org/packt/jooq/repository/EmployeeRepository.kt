package org.packt.jooq.repository

import org.jooq.DSLContext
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
}