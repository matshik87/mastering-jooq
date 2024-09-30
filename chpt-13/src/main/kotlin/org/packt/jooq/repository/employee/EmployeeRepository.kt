package org.packt.jooq.repository.employee

import org.jooq.DAO
import org.packt.jooq.api.responses.EmployeeDetailsSalary
import org.packt.jooq.model.employee.EmployeeRankedBySalary
import org.packt.jooq.model.employee.EmployeeToSale
import org.packt.jooq.model.employee.EmployeeWithSales
import org.packt.jooq.model.office.PersonBaseDetails
import org.packt.jooq.model.schema.tables.pojos.Employee
import org.packt.jooq.model.schema.tables.records.EmployeeRecord
import java.time.LocalDateTime

interface EmployeeRepository : DAO<EmployeeRecord, Employee, Long> {
    fun getTitleByEmployeeId(officeCode: String): List<org.packt.jooq.model.office.Employee>
    fun getEmployeesUpToSalary(salary: Int): List<EmployeeDetailsSalary>
    fun getByIdWithException(employeeNumber: Long): Employee
    fun getById(employeeNumber: Long): Employee
    fun getEmployees(limit: Int): List<Employee>
    fun getEmployeesWithSalaryGreaterThanAverage(): List<Employee>
    fun getBasicDetailsUnion(): List<PersonBaseDetails>
    fun getEmployeeWithSales(): List<EmployeeWithSales>
    fun getEmployeeSalaryToSales(): List<EmployeeToSale>
    fun getEmployeeAsJson(): String?
    fun getOfficeByEmployee(employeeNumber: Long): Unit
    fun pageByOfficeCodeAndSalary(officeCode: String, salary: Int): List<Employee>
    fun findSalesResp(isSaleRepresentative: Boolean): List<Employee>
    fun getEmployeeTitles(): List<String>
    fun getTime(): LocalDateTime
    fun dayOfWeek(): Int
    fun employeesBySalary(): List<EmployeeRankedBySalary>
}