package org.packt.jooq.repository.office

import org.jooq.DSLContext
import org.jooq.impl.DAOImpl
import org.jooq.impl.DSL
import org.packt.jooq.model.office.*
import org.packt.jooq.model.schema.tables.pojos.Employee
import org.packt.jooq.model.schema.tables.pojos.Office
import org.packt.jooq.model.schema.tables.records.OfficeRecord
import org.packt.jooq.model.schema.tables.references.CUSTOMERDETAIL
import org.packt.jooq.model.schema.tables.references.EMPLOYEE
import org.packt.jooq.model.schema.tables.references.OFFICE
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional

@Repository
class OfficeRepositoryImpl(private val context: DSLContext) :
    DAOImpl<OfficeRecord, Office, String>(OFFICE, Office::class.java, context.configuration()),
    OfficeRepository {
    private val logger: Logger = LoggerFactory.getLogger(this::class.java)

    @Transactional(readOnly = true)
    override fun findOfficesInTerritory(territory: String): MutableList<OfficeEntity> {
        return context.selectFrom(OFFICE)
            .where(org.packt.jooq.model.schema.tables.Office.OFFICE.TERRITORY.equal(territory))
            .fetchInto(OfficeEntity::class.java);
    }

    @Transactional(readOnly = true)
    override fun findAllOfficeEntities(): List<OfficeEntity> {
        return context.selectFrom(OFFICE)
            .fetchInto(OfficeEntity::class.java);
    }

    @Transactional(readOnly = true)
    override fun getOfficeWithCity(): List<Office> {
        return context.select(DSL.nvl(OFFICE.CITY, "N/A").`as`(OFFICE.CITY), OFFICE.asterisk().except(OFFICE.CITY))
            .from(OFFICE)
            .fetchInto(Office::class.java)
    }

    @Transactional(readOnly = true)
    override fun getOfficesMatchingPattern(pattern: String): List<Office> {
        return context.selectFrom(OFFICE)
            .where(
                OFFICE.OFFICE_CODE.`in`(
                    DSL.select(OFFICE.OFFICE_CODE)
                        .from(OFFICE)
                        .where(OFFICE.CITY.like("${pattern}%"))
                )
            )
            .fetchInto(Office::class.java)
    }

    @Transactional(readOnly = true)
    override fun getDistinctOffices(): List<Office> {
        return context.select()
            .from(OFFICE)
            .join(CUSTOMERDETAIL)
            .on(OFFICE.POSTAL_CODE.eq(CUSTOMERDETAIL.POSTAL_CODE))
            .where(DSL.row(OFFICE.CITY, OFFICE.COUNTRY).isDistinctFrom(CUSTOMERDETAIL.CITY, CUSTOMERDETAIL.COUNTRY))
            .fetchInto(Office::class.java)
    }

    @Transactional
    override fun createOffice(newOffice: OfficeEntity): Office? {
        return context.insertInto(OFFICE)
            .columns(
                OFFICE.OFFICE_CODE, OFFICE.CITY, OFFICE.PHONE, OFFICE.ADDRESS_LINE_FIRST,
                OFFICE.ADDRESS_LINE_SECOND, OFFICE.STATE, OFFICE.COUNTRY, OFFICE.POSTAL_CODE, OFFICE.TERRITORY,
                OFFICE.INTERNAL_BUDGET
            )
            .values(
                DSL.row(
                    newOffice.officeCode, newOffice.city,
                    newOffice.phone, newOffice.addressLineFirst,
                    newOffice.addressLineSecond,
                    newOffice.state,
                    newOffice.country, newOffice.postalCode,
                    newOffice.territory, newOffice.internalBudget
                )
            )
            .returning()
            .fetchOneInto(Office::class.java)
    }

    @Transactional
    override fun updateCityAndCountry(updateOffice: UpdateOffice) {
        val updateFields = mapOf((OFFICE.CITY to updateOffice.city), (OFFICE.COUNTRY to updateOffice.country))
            .filter { it.value != null }

        if (updateFields.isEmpty()) {
            logger.info("No values were present for the update")
        } else {
            val record = context.newRecord(OFFICE)
            updateFields.forEach { record.set(it.key, it.value) }
            context.update(OFFICE)
                .set(record)
                .where(OFFICE.OFFICE_CODE.eq(updateOffice.officeCode))
                .execute().let { logger.info("Update was performed: ${it > 0}") }
        }
    }

    @Transactional(readOnly = true)
    override fun getAllOfficeDetails(): List<OfficeData> {
        return context.selectFrom(OFFICE)
            .map {
                it.into(OfficeData::class.java).copy(details = it.into(AddressDetails::class.java))
//                OfficeData(it.get(OFFICE.OFFICE_CODE), it.into(AddressDetails::class.java))
            }
    }

    override fun removeOffice(officeCode: String) {
        context.deleteFrom(OFFICE)
            .where(OFFICE.OFFICE_CODE.equal(officeCode))
            .execute()
    }

    @Transactional
    override fun createNewOffice(newOffice: OfficeEntity): Office {
        val record = context.newRecord(OFFICE)
        updateRecordWithPayload(record, newOffice)
        record.officeCode = newOffice.officeCode
        record.insert()
        logger.info("New records was inserted: ${record.getValue(OFFICE.OFFICE_CODE)}")
        return record.into(Office::class.java)
    }

    @Transactional
    override fun updateExistingOffice(newOffice: OfficeEntity): Office {
        val record = context.fetchSingle(OFFICE, OFFICE.OFFICE_CODE.eq(newOffice.officeCode))
        updateRecordWithPayload(record, newOffice)
        record.update()
        logger.info("New records was updated: ${record.getValue(OFFICE.OFFICE_CODE)}")
        return record.into(Office::class.java)
    }

    private fun updateRecordWithPayload(record: OfficeRecord, office: OfficeEntity) {
        office.city?.let { record.city = it }
        office.phone?.let { record.phone = it }
        office.addressLineFirst?.let { record.addressLineFirst = it }
        office.addressLineSecond?.let { record.addressLineSecond = it }
        office.state?.let { record.state = it }
        office.country?.let { record.country = it }
        office.postalCode?.let { record.postalCode = it }
        office.territory?.let { record.territory = it }
        office.internalBudget?.let { record.internalBudget = it }
    }

    override fun getOfficesByEmployeeDensity(min: Int, max: Int): Map<Office, List<Employee>> {
        val denseRankField = "rank"
        val temporaryTable = "tmp"
        return context.transactionResult { transactional ->
            DSL.using(transactional).select()
                .from(
                    DSL.select(
                        OFFICE.OFFICE_CODE,
                        OFFICE.CITY,
                        OFFICE.COUNTRY,
                        OFFICE.PHONE,
                        OFFICE.STATE,
                        OFFICE.POSTAL_CODE,
                        OFFICE.ADDRESS_LINE_FIRST,
                        OFFICE.ADDRESS_LINE_SECOND,
                        EMPLOYEE.EMPLOYEE_NUMBER,
                        EMPLOYEE.FIRST_NAME,
                        EMPLOYEE.LAST_NAME,
                        EMPLOYEE.JOB_TITLE,
                        EMPLOYEE.EMAIL,
                        EMPLOYEE.SALARY,
                        EMPLOYEE.COMMISSION,
                        DSL.denseRank().over().orderBy(OFFICE.OFFICE_CODE, OFFICE.CITY).`as`(denseRankField)
                    )
                        .from(OFFICE)
                        .join(EMPLOYEE)
                        .on(OFFICE.OFFICE_CODE.eq(EMPLOYEE.OFFICE_CODE)).asTable(temporaryTable)
                ).where(DSL.field(DSL.name(temporaryTable, denseRankField)).between(min, max))
                .fetchGroups(Office::class.java, Employee::class.java)
        }
    }

    //TODO: a commercial feature;/
    override fun getOfficesByEmployeeDensityUsingQualifier(min: Int, max: Int): Map<Office, List<Employee>> {
        return context.transactionResult { transactional ->
            DSL.using(transactional).select(
                OFFICE.OFFICE_CODE,
                OFFICE.CITY,
                OFFICE.COUNTRY,
                OFFICE.PHONE,
                OFFICE.STATE,
                OFFICE.POSTAL_CODE,
                OFFICE.ADDRESS_LINE_FIRST,
                OFFICE.ADDRESS_LINE_SECOND,
                EMPLOYEE.EMPLOYEE_NUMBER,
                EMPLOYEE.FIRST_NAME,
                EMPLOYEE.LAST_NAME,
                EMPLOYEE.JOB_TITLE,
                EMPLOYEE.EMAIL,
                EMPLOYEE.SALARY,
                EMPLOYEE.COMMISSION
            )
                .from(OFFICE)
                .join(EMPLOYEE)
                .on(OFFICE.OFFICE_CODE.eq(EMPLOYEE.OFFICE_CODE))
                .qualify(
                    DSL.denseRank().over(DSL.orderBy(OFFICE.OFFICE_CODE, OFFICE.CITY))
                        .between(min, max)
                ).fetchGroups(Office::class.java, Employee::class.java)
        }
    }

    override fun funTriesWithOffice(): List<OfficeTmp> {
        return context.transactionResult { transactional ->
            DSL.using(transactional).select(
                OFFICE.OFFICE_CODE, DSL.nullif(OFFICE.COUNTRY, "").`as`("country_sth")
            ).from(OFFICE)
                .fetch()
        }.into(OfficeTmp::class.java)
    }

    override fun getSalariesByOffice(): List<SalaryByOffice> {
        return context.transactionResult { transactional ->
            DSL.using(transactional)
                .select(
                    OFFICE.OFFICE_CODE, OFFICE.CITY, OFFICE.COUNTRY, EMPLOYEE.FIRST_NAME, EMPLOYEE.LAST_NAME,
                    EMPLOYEE.SALARY,
                    DSL.lead(EMPLOYEE.SALARY, 1, 0).over()
                        .partitionBy(OFFICE.OFFICE_CODE).orderBy(EMPLOYEE.SALARY).`as`("next_salary")
                ).from(OFFICE)
                .innerJoin(EMPLOYEE)
                .on(OFFICE.OFFICE_CODE.eq(EMPLOYEE.OFFICE_CODE))
                .fetch { it.into(SalaryByOffice::class.java) }
        }
    }

    override fun getDetailedOfficeInfo(): List<OfficeSalaryDetails> {
        return context.transactionResult { transactional ->
            val avgPerOfficeTable = "avg_per_office"
            val avgSalaryPerOfficeColumn = "avg_salary_per_office"
            val minSalaryTable = "min_salary_office"
            val minSalaryColumn = "min_salary"
            val maxSalaryPerOfficeTable = "max_salary_per_office"
            val maxSalaryColumn = "max_salary"
            val officeCodeColumn = "office_code"
            DSL.using(transactional).with(avgPerOfficeTable)
                .`as`(
                    DSL.select(
                        EMPLOYEE.OFFICE_CODE.`as`(officeCodeColumn),
                        DSL.avg(EMPLOYEE.SALARY).`as`(avgSalaryPerOfficeColumn)
                    )
                        .from(EMPLOYEE).groupBy(EMPLOYEE.OFFICE_CODE)
                ).with(minSalaryTable).`as`(
                    DSL.select(
                        EMPLOYEE.OFFICE_CODE.`as`(officeCodeColumn),
                        DSL.min(EMPLOYEE.SALARY).`as`(minSalaryColumn)
                    ).from(EMPLOYEE)
                        .groupBy(EMPLOYEE.OFFICE_CODE)
                ).with(maxSalaryPerOfficeTable).`as`(
                    DSL.select(
                        EMPLOYEE.OFFICE_CODE.`as`(officeCodeColumn),
                        DSL.max(EMPLOYEE.SALARY).`as`(maxSalaryColumn)
                    ).from(EMPLOYEE)
                        .groupBy(EMPLOYEE.OFFICE_CODE)
                ).select()
                .from(DSL.name(avgPerOfficeTable))
                .join(DSL.name(minSalaryTable)).on(
                    DSL.field(DSL.name(avgPerOfficeTable, officeCodeColumn)).eq(DSL.field(DSL.name(minSalaryTable, officeCodeColumn)))
                )
                .join(DSL.name(maxSalaryPerOfficeTable)).on(
                    DSL.field(DSL.name(avgPerOfficeTable, officeCodeColumn)).eq(DSL.field(DSL.name(maxSalaryPerOfficeTable, officeCodeColumn)))
                ).orderBy(DSL.field(DSL.name(avgPerOfficeTable, officeCodeColumn))).fetch()
        }.into(OfficeSalaryDetails::class.java)
    }

    override fun getId(instance: Office?): String? = instance?.officeCode
}