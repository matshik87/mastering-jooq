package org.packt.jooq.repository.employee

import org.jooq.Comparator
import org.jooq.DSLContext
import org.jooq.DatePart
import org.jooq.Functions.nullOnAnyNull
import org.jooq.Records.mapping
import org.jooq.impl.DAOImpl
import org.jooq.impl.DSL
import org.packt.jooq.api.responses.EmployeeDetailsSalary
import org.packt.jooq.model.employee.*
import org.packt.jooq.model.error.ResourceNotFoundException
import org.packt.jooq.model.office.PersonBaseDetails
import org.packt.jooq.model.schema.keys.EMPLOYEE__EMPLOYEE_OFFICE_FK
import org.packt.jooq.model.schema.tables.pojos.Employee
import org.packt.jooq.model.schema.tables.records.EmployeeRecord
import org.packt.jooq.model.schema.tables.references.CUSTOMER
import org.packt.jooq.model.schema.tables.references.EMPLOYEE
import org.packt.jooq.model.schema.tables.references.OFFICE
import org.packt.jooq.model.schema.tables.references.SALE
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDateTime

@Repository
class EmployeeRepositoryImpl(
    private val context: DSLContext,
) :
    DAOImpl<EmployeeRecord, Employee, Long>(EMPLOYEE, Employee::class.java, context.configuration()),
    EmployeeRepository {
    private val logger: Logger = LoggerFactory.getLogger(this::class.java)

    @Transactional(readOnly = true)
    override fun getTitleByEmployeeId(officeCode: String): List<org.packt.jooq.model.office.Employee> {
        return context.select(EMPLOYEE.JOB_TITLE)
            .from(EMPLOYEE)
            .where(EMPLOYEE.OFFICE_CODE.eq(officeCode))
            .fetchInto(org.packt.jooq.model.office.Employee::class.java)
    }

    @Transactional(readOnly = true)
    override fun getById(employeeNumber: Long): Employee {
        return context.select(EMPLOYEE.asterisk())
            .from(EMPLOYEE)
            .where(EMPLOYEE.EMPLOYEE_NUMBER.eq(employeeNumber))
            .fetchOptionalInto(Employee::class.java)
            .orElseThrow { ResourceNotFoundException("Employee could not be found by id $employeeNumber") }
    }

    @Transactional(readOnly = true)
    override fun getByIdWithException(employeeNumber: Long): Employee {
        return context.select(EMPLOYEE.asterisk())
            .from(EMPLOYEE)
            .where(EMPLOYEE.EMPLOYEE_NUMBER.eq(employeeNumber))
            .fetchSingleInto(Employee::class.java)
    }

    @Transactional(readOnly = true)
    override fun getEmployeesUpToSalary(salary: Int): List<EmployeeDetailsSalary> {
        val salaryParam = DSL.`val`(salary)
        return context.select(EMPLOYEE.FIRST_NAME, EMPLOYEE.LAST_NAME, salaryParam.`as`("expected"), EMPLOYEE.SALARY)
            .from(EMPLOYEE)
            .where(EMPLOYEE.SALARY.le(salaryParam))
            .map { EmployeeDetailsSalary(it.value1(), it.value2(), it.value3(), it.value4()) }
            .toList()
    }

    @Transactional(readOnly = true)
    override fun getEmployees(perPage: Int): List<Employee> {
        val limit = 5
        val offset = limit * perPage
        return context.selectFrom(EMPLOYEE)
            .limit(offset, limit)
            .fetchInto(Employee::class.java)
    }

    @Transactional(readOnly = true)
    override fun getEmployeesWithSalaryGreaterThanAverage(): List<Employee> {
        return context.select(EMPLOYEE)
            .from(EMPLOYEE)
            .where(
                EMPLOYEE.SALARY.coerce(BigDecimal::class.java)
                    .ge(DSL.select(DSL.avg(EMPLOYEE.SALARY).plus(25000)).from(EMPLOYEE))
            )
            .fetchInto(Employee::class.java)
    }

    @Transactional(readOnly = true)
    override fun getBasicDetailsUnion(): List<PersonBaseDetails> {
        return context.select(
            DSL.concat(
                EMPLOYEE.FIRST_NAME, DSL.inline(" "),
                EMPLOYEE.LAST_NAME
            ).`as`("fullname"),
            DSL.`inline`("Employee").`as`("contactType")
        )
            .from(EMPLOYEE)
            .union(
                DSL.select(
                    DSL.concat(
                        CUSTOMER.CONTACT_FIRST_NAME,
                        DSL.inline(" "),
                        CUSTOMER.CONTACT_LAST_NAME
                    ).`as`("fullen"),
                    DSL.`inline`("Customer").`as`("customeren")
                ).from(CUSTOMER)
            )
            .fetch { PersonBaseDetails(it.value1(), it.value2()) }
    }

    @Transactional(readOnly = true)
    override fun getEmployeeWithSales(): List<EmployeeWithSales> {
        return context.select(EMPLOYEE.FIRST_NAME, EMPLOYEE.LAST_NAME, SALE.SALE_)
            .from(EMPLOYEE)
            .leftOuterJoin(SALE)
            .on(EMPLOYEE.EMPLOYEE_NUMBER.eq(SALE.EMPLOYEE_NUMBER))
            .map {
                EmployeeWithSales(it.value1(), it.value2(), it.value3()?.let { value ->
                    BigDecimal.valueOf(value)
                })
            }
    }

    @Transactional(readOnly = true)
    override fun getEmployeeSalaryToSales(): List<EmployeeToSale> {
        return context.select(EMPLOYEE.SALARY, SALE.SALE_)
            .from(EMPLOYEE)
            .leftJoin(SALE)
            .on(EMPLOYEE.EMPLOYEE_NUMBER.eq(SALE.EMPLOYEE_NUMBER))
            .fetch(mapping(nullOnAnyNull(::EmployeeToSale)))
    }

    @Transactional(readOnly = true)
    override fun getEmployeeAsJson(): String? {
        return context.select(
            EMPLOYEE.FIRST_NAME, EMPLOYEE.LAST_NAME, EMPLOYEE.EMPLOYEE_NUMBER, EMPLOYEE.EMAIL,
            EMPLOYEE.JOB_TITLE, EMPLOYEE.OFFICE_CODE
        )
            .from(EMPLOYEE)
            .fetch()
            .formatJSON();
    }

    @Transactional(readOnly = true)
    override fun getOfficeByEmployee(employeeNumber: Long): Unit {
        val employees = context.fetch(EMPLOYEE, EMPLOYEE.EMPLOYEE_NUMBER.eq(employeeNumber))
        EMPLOYEE__EMPLOYEE_OFFICE_FK.fetchParents(employees).forEach { office ->
            logger.info(
                "{} works at {} in {}", employeeNumber, office.getValue(OFFICE.OFFICE_CODE),
                office.getValue(OFFICE.CITY)
            )
        }

        context.selectFrom(EMPLOYEE)
            .where(EMPLOYEE.EMPLOYEE_NUMBER.eq(employeeNumber))
            .fetchStream().use { record ->
                record.forEach { employee ->
                    logger.info(
                        "Employee: {} {}",
                        employee.getValue(EMPLOYEE.FIRST_NAME),
                        employee.getValue(EMPLOYEE.LAST_NAME)
                    )
                    val officeRecord = employee.fetchParent(EMPLOYEE__EMPLOYEE_OFFICE_FK)
                    logger.info(
                        "works at {} in {}", officeRecord!!.getValue(OFFICE.OFFICE_CODE),
                        officeRecord.getValue(OFFICE.CITY)
                    )
                }
            }
    }

    override fun pageByOfficeCodeAndSalary(officeCode: String, salary: Int): List<Employee> {
        return context.transactionResult { transactional ->
            DSL.using(transactional).selectFrom(EMPLOYEE)
                .orderBy(EMPLOYEE.OFFICE_CODE, EMPLOYEE.SALARY.desc())
                .seek(officeCode, salary)
                .limit(5)
                .fetch()
        }.into(Employee::class.java)
    }

    override fun findSalesResp(isSaleRepresentative: Boolean): List<Employee> {
        return context.transactionResult { transactional ->
            DSL.using(transactional).selectFrom(EMPLOYEE)
                .where(
                    EMPLOYEE.SALARY.compare(
                        if (isSaleRepresentative) Comparator.IN else Comparator.NOT_IN,
                        DSL.select(EMPLOYEE.SALARY).from(EMPLOYEE).where(EMPLOYEE.SALARY.lt(65000))
                    )
                )
                .orderBy(EMPLOYEE.SALARY)
                .fetch()
        }.into(Employee::class.java)
    }
//    concat(upper(e.first_name),' ', substr(e.last_name, 1, 1), '. (', lower(e.job_title), rpad(')', 4, '.'))

    override fun getEmployeeTitles(): List<String> {
        return context.transactionResult { transactional ->
            DSL.using(transactional).select(
                DSL.concat(
                    DSL.upper(EMPLOYEE.FIRST_NAME), DSL.space(1),
                    DSL.substring(EMPLOYEE.LAST_NAME, 1, 1)
                        .concat(
                            DSL.value(". ("),
                            DSL.lower(EMPLOYEE.JOB_TITLE), DSL.rpad(DSL.`val`(")"), 4, '.')
                        )
                ).`as`("employee_title")
            )
                .from(EMPLOYEE)
                .orderBy(EMPLOYEE.EMPLOYEE_NUMBER)
                .fetch()
        }.map { it.value1() }
    }

    override fun getTime(): LocalDateTime {
        return context.transactionResult { transactional ->
            DSL.using(transactional)
                .fetchValue(DSL.localDateTimeAdd(DSL.currentLocalDateTime(), 5, DatePart.HOUR))
        }
    }

    override fun dayOfWeek(): Int {
        return context.transactionResult { transactional ->
            DSL.using(transactional)
                .fetchValue(DSL.extract(DSL.currentLocalDateTime(), DatePart.DAY_OF_WEEK))
        }
    }

    override fun employeesBySalary(): List<EmployeeRankedBySalary> {
        return context.transactionResult { transactional ->
            DSL.using(transactional).select(
                EMPLOYEE.FIRST_NAME, EMPLOYEE.LAST_NAME,
                EMPLOYEE.SALARY, OFFICE.CITY, OFFICE.COUNTRY, OFFICE.OFFICE_CODE,
                DSL.denseRank().over().partitionBy(OFFICE).orderBy(EMPLOYEE.SALARY.desc()).`as`("salary_rank")
            ).from(EMPLOYEE)
                .join(OFFICE)
                .on(OFFICE.OFFICE_CODE.eq(EMPLOYEE.OFFICE_CODE))
                .fetch()
        }.into(EmployeeRankedBySalary::class.java)
    }

    override fun percentEmployees(): List<EmployeePercentile> {
        return context.transactionResult { transactional ->
            DSL.using(transactional)
                .select(
                    EMPLOYEE.FIRST_NAME,
                    EMPLOYEE.LAST_NAME,
                    EMPLOYEE.SALARY,
                    OFFICE.OFFICE_CODE,
                    OFFICE.CITY,
                    OFFICE.COUNTRY,
                    DSL.round(
                        DSL.percentRank().over().partitionBy(OFFICE.OFFICE_CODE).orderBy(EMPLOYEE.SALARY)
                            .mul(100), 2
                    ).concat("%").`as`("percentile_rank"),
                )
                .from(EMPLOYEE)
                .innerJoin(OFFICE)
                .on(EMPLOYEE.OFFICE_CODE.eq(OFFICE.OFFICE_CODE))
                .fetch()
        }.into(EmployeePercentile::class.java)
    }

    override fun cumeDistribution(): List<EmployeeCumeDist> {
        return context.transactionResult { transactional ->
            DSL.using(transactional)
                .select(
                    EMPLOYEE.FIRST_NAME,
                    EMPLOYEE.LAST_NAME,
                    EMPLOYEE.SALARY,
                    DSL.round(DSL.cumeDist().over().orderBy(EMPLOYEE.SALARY), 2).`as`("cume_dist")
                )
                .from(EMPLOYEE)
                .fetch()
        }.into(EmployeeCumeDist::class.java)
    }

    override fun employeesBySalaryBuckets(buckets: Int): List<EmployeeGroup> {
        return context.transactionResult { transactional ->
            DSL.using(transactional)
                .select(
                    EMPLOYEE.FIRST_NAME,
                    EMPLOYEE.LAST_NAME,
                    EMPLOYEE.SALARY,
                    DSL.ntile(DSL.inline(buckets)).over().orderBy(EMPLOYEE.SALARY.desc()).`as`("salary_group")
                ).from(EMPLOYEE)
                .fetchGroups(DSL.field("salary_group"))
        }.map { EmployeeGroup(it.key, it.value.into(EmployeeData::class.java)) }
    }

    override fun aggregateEmployeesFirstNames(): Unit {
        val employees = context.transactionResult { transactional ->
            DSL.using(transactional).select(
                DSL.groupConcat(DSL.concat(EMPLOYEE.FIRST_NAME, DSL.inline(" "), EMPLOYEE.LAST_NAME))
                    .orderBy(EMPLOYEE.FIRST_NAME.desc(), EMPLOYEE.LAST_NAME.desc())
            ).from(EMPLOYEE).fetch().into(String::class.java)
        }
        logger.info("Employees: result: {}", employees)
    }

    override fun calcEmployees(): Unit {
        context.transactionResult { transactional ->
            DSL.using(transactional).select(
                EMPLOYEE.SALARY,
                DSL.sum(DSL.case_().`when`(EMPLOYEE.JOB_TITLE.eq("Sales Rep"), 1).else_(0)).`as`("SalesRep"),
                DSL.sum(DSL.case_().`when`(EMPLOYEE.JOB_TITLE.ne("Sales Rep"), 1).else_(0)).`as`("Other")
            )
                .from(EMPLOYEE)
                .groupBy(EMPLOYEE.SALARY).fetch()
        }.map { v -> v.value1() to v.value2() }
            .forEach { logger.info("Employees: {} - {}", it.first, it.second) }
    }

    override fun employeesWithUncomissionedSalaries(): List<UncommissionedSalary> {
        return context.transactionResult { transactional ->
            DSL.using(transactional)
                .select(
                    EMPLOYEE.FIRST_NAME,
                    EMPLOYEE.LAST_NAME, EMPLOYEE.SALARY, OFFICE.OFFICE_CODE, OFFICE.CITY, OFFICE.COUNTRY,
                    DSL.sum(EMPLOYEE.SALARY).filterWhere(EMPLOYEE.COMMISSION.isNull).over()
                        .partitionBy(OFFICE.OFFICE_CODE)
                        .`as`("uncommissioned")
                )
                .from(EMPLOYEE)
                .join(OFFICE)
                .on(EMPLOYEE.OFFICE_CODE.eq(OFFICE.OFFICE_CODE))
                .fetch()
        }.into(UncommissionedSalary::class.java)
    }

    override fun cteWithWindow(): Unit {
        context.transaction { transactional ->
            val absentData = "absent_data_grp"
            val dataVal = "data_val"
            DSL.using(transactional).with("t", "data_val", "data_seq", absentData)
                .`as`(
                    DSL.select(
                        EMPLOYEE.EMPLOYEE_NUMBER, DSL.rowNumber().over().orderBy(EMPLOYEE.EMPLOYEE_NUMBER),
                        EMPLOYEE.EMPLOYEE_NUMBER.minus(DSL.rowNumber().over().orderBy(EMPLOYEE.EMPLOYEE_NUMBER))
                    )
                        .from(EMPLOYEE)
                ).select(
                    DSL.field(DSL.name(absentData)),
                    DSL.count(),
                    DSL.min(DSL.field(DSL.name(dataVal))).`as`("start_data_val")
                )
                .from("t")
                .groupBy(DSL.field(absentData))
                .orderBy(DSL.field(absentData))
                .fetch()
                .forEach { logger.info("Result -> $it") }
        }
    }

    override fun getEmployeesAboveAverage(): List<EmployeeAvgSalary> {
        return context.transactionResult { transactional ->
            DSL.using(transactional).select(
                EMPLOYEE.FIRST_NAME, EMPLOYEE.LAST_NAME, DSL.sum(SALE.SALE_),
                DSL.field(DSL.select(DSL.sum(SALE.SALE_)).from(SALE)).divide(
                    DSL.field(DSL.select(DSL.countDistinct(SALE.EMPLOYEE_NUMBER)).from(SALE))
                ).`as`("avg_sales")
            ).from(EMPLOYEE)
                .innerJoin(SALE)
                .on(EMPLOYEE.EMPLOYEE_NUMBER.eq(SALE.EMPLOYEE_NUMBER))
                .groupBy(EMPLOYEE.FIRST_NAME, EMPLOYEE.LAST_NAME)
                .having(
                    DSL.sum(SALE.SALE_).gt(
                        DSL.select(
                            DSL.sum(SALE.SALE_)
                                .divide(DSL.field(DSL.select(DSL.countDistinct(SALE.EMPLOYEE_NUMBER)).from(SALE)))
                        ).from(SALE)
                    )
                ).fetch()
        }.into(EmployeeAvgSalary::class.java)
    }

    override fun getId(instance: Employee?): Long? = instance?.employeeNumber
}