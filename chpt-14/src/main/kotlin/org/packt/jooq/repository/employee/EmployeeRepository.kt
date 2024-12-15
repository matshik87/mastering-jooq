package org.packt.jooq.repository.employee

import org.jooq.DAO
import org.packt.jooq.api.responses.EmployeeDetailsSalary
import org.packt.jooq.model.employee.*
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
    fun percentEmployees(): List<EmployeePercentile>
    fun cumeDistribution(): List<EmployeeCumeDist>
    fun employeesBySalaryBuckets(buckets: Int): List<EmployeeGroup>
    fun aggregateEmployeesFirstNames(): Unit
    fun calcEmployees(): Unit
    fun employeesWithUncomissionedSalaries(): List<UncommissionedSalary>
    fun cteWithWindow(): Unit
    fun getEmployeesAboveAverage(): List<EmployeeAvgSalary>

}