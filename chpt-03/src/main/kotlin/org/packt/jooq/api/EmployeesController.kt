package org.packt.jooq.api

import org.packt.jooq.model.office.Employee
import org.packt.jooq.repository.EmployeeRepository
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/employees")
class EmployeesController(private val repository: EmployeeRepository) {
    @GetMapping("/{id}")
    fun getAllOrders(@PathVariable id: String): ResponseEntity<List<Employee>> {
        return ResponseEntity.ok(repository.getTitleByEmployeeId(id))
    }
}