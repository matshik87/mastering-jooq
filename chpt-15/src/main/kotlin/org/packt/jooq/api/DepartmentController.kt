package org.packt.jooq.api

import org.packt.jooq.model.department.department.Department1
import org.packt.jooq.model.department.department.Department2
import org.packt.jooq.model.department.department.DepartmentWithIndex
import org.packt.jooq.model.department.department.SimpleDepartment
import org.packt.jooq.model.schema.tables.pojos.Department
import org.packt.jooq.repository.department.DepartmentRepository
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/departments")
class DepartmentController(private val repository: DepartmentRepository) {

    @GetMapping("/map1")
    fun getAllOrders(): ResponseEntity<Map<Long?, Department>> {
        return ResponseEntity.ok(repository.getDepartmentsMap())
    }

    @GetMapping("/simple")
    fun getSimpleDepartmentData(): ResponseEntity<List<SimpleDepartment>> {
        return ResponseEntity.ok(repository.getSimpleDepartmentData())
    }

    @GetMapping("/deductions")
    fun getCoalescedResult(): List<Department1> = repository.useCoalesce()

    @GetMapping("/financialIndex")
    fun getDepartmentsWithFinancialIndex(): List<DepartmentWithIndex> = repository.departmentsWithFinIndex()

    @GetMapping("/is")
    fun getOfficesWithCustom(): List<Department2> = repository.getCustomDepartment()

    @GetMapping("filter")
    fun filterIt(): Unit = repository.aggregateDepartments()

    @GetMapping("view/{deptId}")
    fun view(@PathVariable deptId: Long): Unit = repository.viewTopicsByDepartment(deptId)
}