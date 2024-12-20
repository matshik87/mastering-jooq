package org.packt.jooq.repository.department

import org.jooq.DAO
import org.packt.jooq.model.department.department.Department1
import org.packt.jooq.model.department.department.Department2
import org.packt.jooq.model.department.department.DepartmentWithIndex
import org.packt.jooq.model.department.department.SimpleDepartment
import org.packt.jooq.model.schema.tables.pojos.Department
import org.packt.jooq.model.schema.tables.records.DepartmentRecord

interface DepartmentRepository : DAO<DepartmentRecord, Department, Long> {
    fun getDepartmentsMap(): Map<Long?, Department>
    fun getSimpleDepartmentData(): List<SimpleDepartment>
    fun useCoalesce(): List<Department1>
    fun departmentsWithFinIndex(): List<DepartmentWithIndex>
    fun getCustomDepartment(): List<Department2>
    fun aggregateDepartments(): Unit
    fun viewTopicsByDepartment(departmentId: Long): Unit
}