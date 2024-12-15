package org.packt.jooq.api

import org.packt.jooq.api.responses.EmployeeDetailsSalary
import org.packt.jooq.model.employee.*
import org.packt.jooq.model.office.Employee
import org.packt.jooq.model.office.PersonBaseDetails
import org.packt.jooq.repository.employee.EmployeeRepository
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.time.LocalDateTime

@RestController
@RequestMapping("/employees")
class EmployeesController(private val repository: EmployeeRepository) {
    @GetMapping("/{id}")
    fun getAllOrders(@PathVariable id: String): ResponseEntity<List<Employee>> {
        return ResponseEntity.ok(repository.getTitleByEmployeeId(id))
    }

    @GetMapping("/number/{id}")
    fun getEmployeeByNumber(@PathVariable id: Long): ResponseEntity<org.packt.jooq.model.schema.tables.pojos.Employee> {
        return ResponseEntity.ok(repository.getById(id))
    }

    @GetMapping("/number/{id}/error")
    fun getEmployeeByNumberWithError(@PathVariable id: Long): ResponseEntity<org.packt.jooq.model.schema.tables.pojos.Employee> {
        return ResponseEntity.ok(repository.getByIdWithException(id))
    }

    @GetMapping("/bySalary/{baseSalary}")
    fun getShortDetailsByBaseSalary(@PathVariable baseSalary: Int): ResponseEntity<List<EmployeeDetailsSalary>> {
        return ResponseEntity.ok(repository.getEmployeesUpToSalary(baseSalary))
    }

    @GetMapping("/page/{page}")
    fun getEmployeesByPage(@PathVariable page: Int): ResponseEntity<List<org.packt.jooq.model.schema.tables.pojos.Employee>> {
        return ResponseEntity.ok(repository.getEmployees(page))
    }

    @GetMapping("/avgSalary")
    fun getEmployeesByPage(): ResponseEntity<List<org.packt.jooq.model.schema.tables.pojos.Employee>> {
        return ResponseEntity.ok(repository.getEmployeesWithSalaryGreaterThanAverage())
    }

    @GetMapping("/basic")
    fun getBasicData(): ResponseEntity<List<PersonBaseDetails>> {
        return ResponseEntity.ok(repository.getBasicDetailsUnion())
    }

    @GetMapping("/sales")
    fun getEmployeesWithSales(): ResponseEntity<List<EmployeeWithSales>> {
        return ResponseEntity.ok(repository.getEmployeeWithSales())
    }

    @GetMapping("/map1")
    fun getEmployeeToItsSales(): ResponseEntity<List<EmployeeToSale>> {
        return ResponseEntity.ok(repository.getEmployeeSalaryToSales())
    }

    @GetMapping("/json")
    fun getEmployeeAsJson(): ResponseEntity<String> {
        return ResponseEntity.ok(repository.getEmployeeAsJson())
    }

    @GetMapping("/list/{employeeNumber}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun listOfficeByEmployee(@PathVariable employeeNumber: Long): Unit {
        repository.getOfficeByEmployee(employeeNumber)
    }

    @GetMapping("/page/{officeCode}/{salary}")
    @ResponseStatus(HttpStatus.OK)
    fun pageByOfficeCodeAndSalary(
        @PathVariable officeCode: String,
        @PathVariable salary: Int
    ): List<org.packt.jooq.model.schema.tables.pojos.Employee> {
        return repository.pageByOfficeCodeAndSalary(officeCode, salary)
    }

    @GetMapping("cond/{isSalesRepresentative}")
    @ResponseStatus(HttpStatus.OK)
    fun getEmployeesByCondition(@PathVariable isSalesRepresentative: Boolean): List<org.packt.jooq.model.schema.tables.pojos.Employee> {
        return repository.findSalesResp(isSalesRepresentative)
    }

    @GetMapping("/titles")
    fun getEmployeeTitles(): List<String> = repository.getEmployeeTitles()

    @GetMapping("/time")
    fun getTimeIn5Hour(): LocalDateTime = repository.getTime()

    @GetMapping("/day")
    fun getDayOfWeek(): Int = repository.dayOfWeek()

    @GetMapping("/rankedBySalary")
    fun rankBySalary(): List<EmployeeRankedBySalary> = repository.employeesBySalary()

    @GetMapping("/percent")
    fun percent(): List<EmployeePercentile> = repository.percentEmployees()

    @GetMapping("/cume")
    fun cume(): List<EmployeeCumeDist> = repository.cumeDistribution()

    @GetMapping("/bucket/{buckets}")
    fun getBucketedEmployees(@PathVariable buckets: Int): List<EmployeeGroup> =
        repository.employeesBySalaryBuckets(buckets)

    @GetMapping("firstNames")
    fun getFirstNames(): Unit {
        repository.aggregateEmployeesFirstNames()
    }

    @GetMapping("l1")
    fun l1(): Unit = repository.calcEmployees()

    @GetMapping("cumulativeSalary")
    fun cumulativeSalary(): List<UncommissionedSalary> = repository.employeesWithUncomissionedSalaries()

    @GetMapping("cteWin")
    fun cteWithWindow(): Unit = repository.cteWithWindow()

    @GetMapping("employeeAvg")
    fun employeeWithAvgSalary(): List<EmployeeAvgSalary> = repository.getEmployeesAboveAverage()
}