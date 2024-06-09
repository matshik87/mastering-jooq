package org.packt.jooq.repository.department

import org.jooq.DSLContext
import org.jooq.impl.DAOImpl
import org.packt.jooq.model.department.department.SimpleDepartment
import org.packt.jooq.model.schema.tables.pojos.Department
import org.packt.jooq.model.schema.tables.records.DepartmentRecord
import org.packt.jooq.model.schema.tables.references.DEPARTMENT
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional

@Transactional(readOnly = true)
@Repository
class DepartmentRepositoryImpl(private val context: DSLContext) :
    DAOImpl<DepartmentRecord, Department, Long>(DEPARTMENT, Department::class.java, context.configuration()),
    DepartmentRepository {

    override fun getDepartmentsMap(): Map<Long?, Department> {
        return context.selectFrom(DEPARTMENT)
            .fetchMap(DEPARTMENT.DEPARTMENT_ID, Department::class.java)
    }

    override fun getSimpleDepartmentData(): List<SimpleDepartment> {
        return context.select(
            DEPARTMENT.NAME.`as`("departmentName"), DEPARTMENT.CODE.`as`("departmentcode"),
            DEPARTMENT.TOPIC.`as`("departmentTopics")
        )
            .from(DEPARTMENT)
            .map{
                SimpleDepartment(it.value1(), it.value2(), it.value3())
            }.toList()
    }

    override fun getId(instance: Department?): Long? = instance?.departmentId
}