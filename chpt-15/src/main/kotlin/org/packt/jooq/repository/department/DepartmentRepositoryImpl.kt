package org.packt.jooq.repository.department

import org.jooq.DSLContext
import org.jooq.impl.DAOImpl
import org.jooq.impl.DSL
import org.packt.jooq.model.department.department.Department1
import org.packt.jooq.model.department.department.Department2
import org.packt.jooq.model.department.department.DepartmentWithIndex
import org.packt.jooq.model.department.department.SimpleDepartment
import org.packt.jooq.model.schema.routines.references.departmentTopicArr
import org.packt.jooq.model.schema.tables.pojos.Department
import org.packt.jooq.model.schema.tables.records.DepartmentRecord
import org.packt.jooq.model.schema.tables.references.DEPARTMENT
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Repository
import java.math.BigDecimal

@Repository
class DepartmentRepositoryImpl(private val context: DSLContext) :
    DAOImpl<DepartmentRecord, Department, Long>(DEPARTMENT, Department::class.java, context.configuration()),
    DepartmentRepository {
    private val logger: Logger = LoggerFactory.getLogger(this::class.java)

    override fun getDepartmentsMap(): Map<Long?, Department> {
        return context.transactionResult { transactional ->
            DSL.using(transactional).selectFrom(DEPARTMENT)
                .fetch()
        }.intoMap(DEPARTMENT.DEPARTMENT_ID, Department::class.java)
    }

    override fun getSimpleDepartmentData(): List<SimpleDepartment> {
        return context.transactionResult { transactional ->
            DSL.using(transactional).select(
                DEPARTMENT.NAME.`as`("departmentName"), DEPARTMENT.CODE.`as`("departmentcode"),
                DEPARTMENT.TOPIC.`as`("departmentTopics")
            )
                .from(DEPARTMENT)
                .fetch()
        }.map {
            SimpleDepartment(it.value1(), it.value2(), it.value3())
        }.toList()
    }

    override fun useCoalesce(): List<Department1> {
        val tmpTable = "t"
        val deductionRate = 0.25f
        return context.transactionResult { transactional ->
            DSL.using(transactional).select(
                DEPARTMENT.DEPARTMENT_ID, DEPARTMENT.NAME, DEPARTMENT.PHONE, DEPARTMENT.OFFICE_CODE,
                DSL.round(
                    DSL.coalesce(
                        DEPARTMENT.CASH,
                        DEPARTMENT.ACCOUNTS_RECEIVABLE,
                        DEPARTMENT.INVENTORIES,
                        DSL.inline(0f)
                    )
                        .mul(deductionRate), 2
                ).`as`("income_deduction"),
                DSL.round(
                    DSL.coalesce(
                        DEPARTMENT.ACCRUED_LIABILITIES,
                        DEPARTMENT.ACCOUNTS_PAYABLE,
                        DEPARTMENT.ST_BORROWING,
                        DSL.inline(0f)
                    ).mul(deductionRate), 2
                ).`as`("expenses_deduction"),
                DSL.coalesce(
                    DEPARTMENT.FORECAST_PROFIT,
                    DSL.select(
                        DSL.avg(DSL.field(DSL.name(tmpTable, DEPARTMENT.FORECAST_PROFIT.name), Double::class.java))
                    ).from(DEPARTMENT.`as`(tmpTable))
                        .where(
                            DSL.field(DSL.name(tmpTable, DEPARTMENT.FORECAST_PROFIT.name)).isNotNull
                                .and(
                                    DSL.coalesce(DSL.field(DSL.name(tmpTable, DEPARTMENT.PROFIT.name)), 0)
                                        .gt(DSL.coalesce(DEPARTMENT.PROFIT, 0))
                                )
                        )
                ).`as`("fill_forecast_profit")
            )
                .from(DEPARTMENT)
                .orderBy(DEPARTMENT.DEPARTMENT_ID)
                .fetch()
        }.into(Department1::class.java)
    }

    override fun departmentsWithFinIndex(): List<DepartmentWithIndex> {
        return context.transactionResult { transactional ->
            DSL.using(transactional).select(
                DEPARTMENT.NAME, DEPARTMENT.OFFICE_CODE, DEPARTMENT.LOCAL_BUDGET,
                DSL.if_(DEPARTMENT.LOCAL_BUDGET.isNull, 0, DSL.round(DEPARTMENT.LOCAL_BUDGET.mul(0.25), 4)).mul(2)
                    .divide(100).`as`("financial_index"),
                DSL.case_(DEPARTMENT.NAME)
                    .`when`("Advertising", "Publicity and promotion")
                    .`when`("Accounting", "Monetary and business")
                    .`when`("Logistics", "Facilities and supplies")
                    .`when`("HR", "Nobody knows what exactly they are doing")
                    .else_("Sth else").`as`("department_description"),
                DSL.iif(DEPARTMENT.LOCAL_BUDGET.isNull, "No budget", "Has Budget").`as`("budget_status")
            ).from(DEPARTMENT)
                .fetch()
        }.into(DepartmentWithIndex::class.java)
    }

    override fun getCustomDepartment(): List<Department2> {
        return context.transactionResult { transactional ->
            DSL.using(transactional).select(
                DEPARTMENT.DEPARTMENT_ID, DEPARTMENT.NAME,
                DSL.ifnull(DEPARTMENT.LOCAL_BUDGET, BigDecimal.ZERO).`as`("budget_if"),
                DSL.isnull(DEPARTMENT.LOCAL_BUDGET, BigDecimal.ZERO).`as`("budget_is")
            ).from(DEPARTMENT)
                .fetch()
        }.into(Department2::class.java)
    }

    //Unsupported by Mysql, but it was worth it
    override fun aggregateDepartments(): Unit {
        context.transactionResult { tranactional ->
            DSL.using(tranactional).select(
                DSL.arrayAgg(DEPARTMENT.ACCOUNTS_RECEIVABLE).filterWhere(DEPARTMENT.ACCOUNTS_RECEIVABLE.isNotNull)
            ).from(DEPARTMENT).fetch()
        }.forEach { logger.info("value: {}", it.value1()) }
    }

    override fun viewTopicsByDepartment(departmentId: Long): Unit {
        context.transaction { transactional ->
            DSL.using(transactional).select(departmentTopicArr(departmentId))
                .fetch().forEach { logger.info("Result: ${it}") }
        }
    }
    override fun getId(instance: Department?): Long? = instance?.departmentId
}