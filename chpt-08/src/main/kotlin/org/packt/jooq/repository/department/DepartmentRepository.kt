package org.packt.jooq.repository.department

import org.jooq.DAO
import org.packt.jooq.model.schema.tables.pojos.Department
import org.packt.jooq.model.schema.tables.records.DepartmentRecord

interface DepartmentRepository : DAO<DepartmentRecord, Department, Long> {
    fun getDepartmentsMap(): Map<Long?, Department>
}