package org.packt.jooq.repository.sales

import org.jooq.*
import org.jooq.impl.DAOImpl
import org.jooq.impl.DSL
import org.packt.jooq.api.responses.NewSale
import org.packt.jooq.model.error.ResourceNotFoundException
import org.packt.jooq.model.sale.*
import org.packt.jooq.model.schema.routines.SalePrice
import org.packt.jooq.model.schema.tables.pojos.Sale
import org.packt.jooq.model.schema.tables.records.SaleRecord
import org.packt.jooq.model.schema.tables.references.*
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDate

@Repository
class SalesRepositoryImpl(private val context: DSLContext) :
    DAOImpl<SaleRecord, Sale, Long>(SALE, Sale::class.java, context.configuration()), SalesRepository {
    private val logger: Logger = LoggerFactory.getLogger(this::class.java)

    @Transactional(readOnly = true)
    override fun findSaleByFiscalYear(year: Int): List<Sale> {
        return context.selectFrom(SALE)
            .where(SALE.FISCAL_YEAR.equal(year))
            .fetchInto(Sale::class.java)
    }

    @Transactional(readOnly = true)
    override fun findSaleAscGtLimit(limit: Double): List<Sale> {
        return context.selectFrom(SALE)
            .where(SALE.SALE_.gt(limit))
            .orderBy(SALE.SALE_.asc())
            .fetchInto(Sale::class.java)
    }

    @Transactional(readOnly = true)
    override fun findSalesForAverage(): List<Sale> {
        val avgSale = DSL.avg(SALE.SALE_).`as`("avgs").coerce(Double::class.java)
        val sen = SALE.EMPLOYEE_NUMBER.`as`("sen")
        val asTable = DSL.table(
            DSL.select(avgSale, sen)
                .from(SALE)
                .groupBy(SALE.EMPLOYEE_NUMBER)
        )
        return context.select(SALE.SALE_ID, SALE.SALE_)
            .from(SALE, asTable)
            .where(SALE.EMPLOYEE_NUMBER.eq(sen).and(SALE.SALE_.lt(avgSale)))
            .fetchInto(Sale::class.java)
    }

    @Transactional(readOnly = true)
    override fun findLargestSalesPerEmployees(): List<Sale> {
        return context.select(SALE.EMPLOYEE_NUMBER, SALE.FISCAL_YEAR, DSL.max(SALE.SALE_).`as`("SALE"))
            .from(SALE)
            .groupBy(SALE.EMPLOYEE_NUMBER, SALE.FISCAL_YEAR)
            .orderBy(SALE.FISCAL_YEAR)
            .fetchInto(Sale::class.java)
    }

    @Transactional
    override fun addSale(newSale: NewSale): Sale? {
        return context.insertInto(SALE)
            .columns(
                SALE.FISCAL_YEAR, SALE.SALE_, SALE.EMPLOYEE_NUMBER, SALE.RATE, SALE.VAT,
                SALE.FISCAL_MONTH, SALE.REVENUE_GROWTH, SALE.TREND
            )
            .values(
                newSale.fiscalYear, newSale.sale, newSale.employeeNumber, newSale.rate, newSale.vat,
                newSale.fiscalMonth, newSale.revenueGrowth, newSale.trend
            )
            .returning()
            .fetchOneInto(Sale::class.java)
    }

    override fun getSalesBiggerThan(saleAmount: Double): List<Sale> {
        return context.selectFrom(SALE).fetchStream().use {
            it.filter { record -> record.getValue(SALE.SALE_)?.let { true } ?: false }
                .filter { record -> record.getValue(SALE.SALE_)!! > saleAmount }
                .map { record -> record.into(Sale::class.java) }
                .toList()
        }
    }

    override fun retrieveById(id: Long): Unit {
        val record: SaleRecord = context.fetchSingle(SALE, SALE.SALE_ID.eq(id))
        val newFiscalYear = 2002
        record.fiscalYear = newFiscalYear
        val original1 = record.original()
        val originalYear = record.original(SALE.FISCAL_YEAR)
        logger.info("changed: ${record.fiscalYear} vs original: ${originalYear}")
        logger.info("record was changed: ${record.changed()}")
        logger.info("record wasnt changed: ${original1.changed()}")
        record.reset()
        logger.info("Previously changed record is now changed: ${record.changed()}")
        record.fiscalYear = newFiscalYear
        logger.info("Refreshing record")
        record.refresh()
    }

    override fun updateSaleAmountForEmployee(employeeNumber: Long, fiscalYear: Int): Unit {
        context.transaction { transactional ->
            val recordsAffected = DSL.using(transactional).update(SALE)
                .set(
                    SALE.SALE_,
                    DSL.case_().`when`(SALE.RATE.eq(RateTypes.SILVER), SALE.SALE_.plus(100))
                        .`when`(SALE.RATE.eq(RateTypes.GOLD), SALE.SALE_.plus(500))
                        .`when`(SALE.RATE.eq(RateTypes.PLATINUM), SALE.SALE_.plus(1000))
                        .else_(SALE.SALE_.plus(0.01))
                ).where(SALE.EMPLOYEE_NUMBER.eq(employeeNumber).and(SALE.FISCAL_YEAR.equal(fiscalYear)))
                .execute()
            logger.info("Employee $employeeNumber has sales updated: ${recordsAffected >= 1}")
        }
    }

    override fun updateRateForYear(employeeNumber: Long, year: Int, rateType: RateTypes): Sale {
        return context.transactionResult { transactional ->
            val affectedRecords = DSL.using(transactional).update(SALE)
                .set(SALE.RATE, rateType)
                .where(
                    SALE.EMPLOYEE_NUMBER.eq(employeeNumber)
                        .and(SALE.FISCAL_YEAR.eq(year))
                        .and(SALE.RATE.isNull.or(SALE.RATE.notEqual(rateType)))
                )
                .execute()

            logger.info("Employee $employeeNumber for fiscal year $year was updated with rate type of ${rateType}: ${affectedRecords >= 1}")
            DSL.using(transactional).selectFrom(SALE)
                .where(SALE.EMPLOYEE_NUMBER.eq(employeeNumber).and(SALE.FISCAL_YEAR.eq(year)))
                .fetch()
        }.into(Sale::class.java).firstOrNull()
            ?: throw ResourceNotFoundException("Employee ${employeeNumber} was not found")
    }

    override fun filterByFiscalYear(fiscalYear: Int): List<Sale> {
        return context.transactionResult { transactional ->
            filterSales(transactional, conditionForSales(SaleConditions(fiscalYear = fiscalYear)))
        }.into(Sale::class.java)
    }

    override fun filterByTrend(trend: Trends): List<Sale> {
        return context.transactionResult { transactional ->
            filterSales(transactional, conditionForSales(SaleConditions(trend = trend)))
        }.into(Sale::class.java)
    }

    override fun filterByMultipleConditions(saleConditions: SaleConditions): List<Sale> {
        return context.transactionResult { transactional ->
            filterSales(transactional, conditionForSales(saleConditions))
        }.into(Sale::class.java)
    }

    private fun filterSales(transactional: Configuration, conditions: List<Condition>): Result<SaleRecord> {
        val selectQuery = getSelectQueryFor(transactional, conditions)
        return selectQuery.fetch()
    }

    private fun conditionForSales(salesConditions: SaleConditions): List<Condition> {
        val conditions = mutableListOf<Condition>()
        salesConditions.trend?.let { conditions.add(getCondition { s -> s.TREND.eq(it) }) }
        salesConditions.fiscalYear?.let { conditions.add(getCondition { s -> s.FISCAL_YEAR.eq(it) }) }
        salesConditions.employeeNumber?.let { conditions.add(getCondition { s -> s.EMPLOYEE_NUMBER.eq(it) }) }
        return conditions.toList()
    }

    private fun getCondition(function: (org.packt.jooq.model.schema.tables.Sale) -> Condition): Condition =
        function.invoke(SALE)

    private fun getSelectQueryFor(
        transactional: Configuration?,
        conditions: List<Condition>
    ): SelectQuery<SaleRecord> {
        val selectQuery = DSL.using(transactional)
            .selectQuery(SALE)
        selectQuery.addConditions(conditions)
        return selectQuery
    }

    override fun meanSales(): List<NaughtyAnnualSales> {
        return context.transactionResult { transactional ->
            DSL.using(transactional).select(
                SALE.FISCAL_YEAR,
                DSL.count().div(DSL.sum(DSL.inline(1).divide(SALE.SALE_))).`as`("harmonic_mean"),
                DSL.exp(DSL.avg(DSL.ln(SALE.SALE_))).`as`("geometric_mean")
            ).from(SALE)
                .groupBy(SALE.FISCAL_YEAR)
                .orderBy(SALE.FISCAL_YEAR)
                .fetch()
        }.into(NaughtyAnnualSales::class.java)
    }

    override fun salesRankedByFiscalYear(): List<RankedSalesByYear> {
        return context.transactionResult { transactional ->
            DSL.using(transactional)
                .select(
                    SALE.EMPLOYEE_NUMBER,
                    SALE.FISCAL_YEAR,
                    DSL.sum(SALE.SALE_).`as`("total_sale"),
                    DSL.rank().over().partitionBy(SALE.FISCAL_YEAR).orderBy(DSL.sum(SALE.SALE_))
                        .`as`("sale_rank")
                )
                .from(SALE)
                .groupBy(SALE.EMPLOYEE_NUMBER, SALE.FISCAL_YEAR)
                .fetch()
        }.into(RankedSalesByYear::class.java)
    }

    override fun denseRankBySales(): List<DenseAnnualSales> {
        return context.transactionResult { transactional ->
            DSL.using(transactional).select(
                SALE.EMPLOYEE_NUMBER,
                SALE.FISCAL_YEAR,
                SALE.SALE_,
                DSL.denseRank().over().partitionBy(SALE.FISCAL_YEAR).orderBy(SALE.SALE_).`as`("sales_rank")
            ).from(SALE)
                .fetch()
        }.into(DenseAnnualSales::class.java)
    }

    override fun topSales(): List<QualifiedSales> {
        return context.transactionResult { transactional ->
            DSL.using(transactional)
                .select(
                    DSL.concat(EMPLOYEE.FIRST_NAME, DSL.inline(" "), EMPLOYEE.LAST_NAME).`as`("name"),
                    SALE.SALE_, SALE.FISCAL_YEAR
                ).from(EMPLOYEE)
                .join(SALE)
                .on(EMPLOYEE.EMPLOYEE_NUMBER.eq(SALE.EMPLOYEE_NUMBER).and(SALE.FISCAL_YEAR.`in`(2003, 2004)))
                .qualify(
                    DSL.cumeDist().over().partitionBy(SALE.FISCAL_YEAR).orderBy(SALE.SALE_.desc())
                        .lt(BigDecimal.valueOf(0.25))
                )
                .fetch()
        }.into(QualifiedSales::class.java)
    }

    override fun getGrowth(fiscalYear: Int): List<MomSaleResult> {
        return context.transactionResult { transactional ->
            DSL.using(transactional)
                .select(
                    SALE.FISCAL_MONTH,
                    SALE.FISCAL_YEAR,
                    SALE.SALE_.`as`("current_sale"),
                    DSL.inline(100).mul(
                        (SALE.SALE_.minus(
                            DSL.lag(SALE.SALE_, 1).over().orderBy(SALE.FISCAL_MONTH)
                        )).divide(
                            DSL.lag(SALE.SALE_, 1).over().orderBy(SALE.FISCAL_MONTH)
                        )
                    ).concat("%").`as`("mom")
                ).from(SALE)
                .where(SALE.FISCAL_YEAR.eq(fiscalYear))
                .orderBy(SALE.FISCAL_MONTH)
                .fetch()
        }.into(MomSaleResult::class.java)
    }

    override fun ratioReport(): List<SaleAnnualRatio> {
        return context.transactionResult { transactional ->
            DSL.using(transactional)
                .select(
                    SALE.EMPLOYEE_NUMBER, SALE.FISCAL_YEAR, SALE.SALE_,
                    DSL.round(
                        DSL.ratioToReport(SALE.SALE_).over().partitionBy(SALE.FISCAL_YEAR), 2
                    ).`as`("ratio_to_report")
                ).from(SALE)
                .fetch()
        }.into(SaleAnnualRatio::class.java)
    }

    override fun salaryRatioByOffices(): List<OfficeRatio> {
        return context.transactionResult { transactional ->
            DSL.using(transactional)
                .select(
                    OFFICE.OFFICE_CODE,
                    DSL.sum(EMPLOYEE.SALARY).`as`("salaries"),
                    DSL.ratioToReport(DSL.sum(EMPLOYEE.SALARY)).over().mul(100).concat("%")
                        .`as`("ratio_to_report")
                )
                .from(EMPLOYEE)
                .join(OFFICE)
                .on(EMPLOYEE.OFFICE_CODE.eq(OFFICE.OFFICE_CODE))
                .groupBy(OFFICE.OFFICE_CODE)
                .orderBy(OFFICE.OFFICE_CODE)
                .fetch()
        }.into(OfficeRatio::class.java)
    }

    override fun cet1(): Unit {
        context.transaction { transactional ->
            val cet = DSL.name("cte_sales").fields("employee_nr", "sales")
                .`as`(DSL.select(SALE.EMPLOYEE_NUMBER, DSL.sum(SALE.SALE_)).from(SALE).groupBy(SALE.EMPLOYEE_NUMBER))
            DSL.using(transactional).with(cet).select()
                .from(cet)
                .where(
                    cet.field("sales", Double::class.java)?.eq(
                        DSL.select(DSL.max(cet.field("sales", Double::class.java))).from(cet)
                    )
                ).fetch()
                .forEach { logger.info("Result: {}", it) }
        }
    }

    override fun cetWithTable(): Unit {
        val tmpTableName = "sales_training"
        val trainingSalesDBTableName = "sales_training_ids"
        val salesIds = "sale_id_tmp"
        context.transaction { transactional ->
            DSL.using(transactional).createTableIfNotExists(tmpTableName).`as`(DSL.selectFrom(SALE)).withNoData()
                .execute()

            DSL.using(transactional).with(trainingSalesDBTableName, salesIds).`as`(
                DSL.select(SALE.SALE_ID)
                    .from(SALE).orderBy(DSL.rand())
                    .limit(10)
            )
                .insertInto(DSL.table(DSL.name(tmpTableName)))
                .select(
                    DSL.select().from(SALE).where(
                        SALE.SALE_ID.notIn(
                            DSL.select(DSL.field(DSL.name(salesIds), Long::class.java))
                                .from(DSL.name(trainingSalesDBTableName))
                        )
                    )
                ).execute()

            DSL.using(transactional).select(DSL.asterisk()).from(tmpTableName)
                .fetch().forEach { logger.info("result: {}", it) }
            DSL.using(transactional).dropTableIfExists(tmpTableName).execute()
        }
    }

    override fun cteAsInsert(): Unit {
        val schema = "office"
        val tmpSale = "tmp_sale"
        context.transaction { transactional ->
            DSL.using(transactional).createTableIfNotExists(DSL.name(schema, tmpSale))
                .`as`(DSL.selectFrom(SALE)).withData().execute()
        }

        val tmpCte = "cte"
        val saleId = "sale_id"
        context.transaction { transactional ->
            DSL.using(transactional).with(tmpCte, saleId)
                .`as`(
                    DSL.insertInto(
                        DSL.table(DSL.name(schema, tmpSale)),
                        DSL.field(DSL.name(schema, tmpSale, "sale_id"), Int::class.java),
                        DSL.field(DSL.name(schema, tmpSale, "fiscal_year"), Int::class.java),
                        DSL.field(DSL.name(schema, tmpSale, "sale"), Double::class.java),
                        DSL.field(DSL.name(schema, tmpSale, "employee_number"), Long::class.java),
                        DSL.field(DSL.name(schema, tmpSale, "fiscal_month"), Int::class.java),
                        DSL.field(DSL.name(schema, tmpSale, "revenue_growth"), Double::class.java)
                    )
                        .values(0, 2005, 1250.55, 1504L, 1, 0.0)
                        //mysql does not support returning on insert
                        .returningResult(DSL.field(DSL.name(tmpSale, saleId), Long::class.java))
                ).selectFrom(DSL.name(tmpCte)).fetch()
                .forEach { logger.info("Result {}", it) }
        }

        context.transaction { transactional ->
            DSL.using(transactional).dropTableIfExists(DSL.name(schema, tmpSale)).execute()
        }
    }

    override fun getResultFromCte(): Unit {
        context.transaction { transactional ->
            val table = "cte"
            val tmpSales = DSL.table(DSL.name("office", "sale_copy"))
            DSL.using(transactional).with(table, "sale_idik", "employee_nbr")
                .`as`(
                    DSL.insertInto(
                        tmpSales,
                        DSL.field(DSL.name("fiscal_year"), Long::class.java),
                        DSL.field(DSL.name("sale"), Double::class.java),
                        DSL.field(DSL.name("employee_number"), Long::class.java),
                        DSL.field(DSL.name("fiscal_month"), Int::class.java),
                        DSL.field(DSL.name("revenue_growth"), Double::class.java)
                    ).values(2005, 1250.55, 1504L, 1, 0.0)
                        .returningResult(
                            DSL.field(DSL.name("sale_id"), Long::class.java),
                            DSL.field(DSL.name("employee_number"), Long::class.java)
                        )
                )
                .selectFrom(DSL.name(table))
                .fetch()
                .forEach { logger.info("Result $it") }
        }
    }

    override fun updateSalesByEmployee(): Unit {
        context.transaction { transactional ->
            DSL.using(transactional).truncate(SALE_COPY).execute()
            DSL.using(transactional).insertInto(SALE_COPY)
                .select(DSL.selectFrom(SALE))
                .execute()
        }

        //update all employees with null comission(in sales)
        context.transaction { transactional ->
            val cteTable = "cte"
            val cteColumn = "employee_nbr"
            DSL.using(transactional).with(cteTable, cteColumn)
                .`as`(
                    DSL.update(SALE_COPY).set(SALE_COPY.REVENUE_GROWTH, 0.0)
                        .where(SALE_COPY.EMPLOYEE_NUMBER.`in`(
                            DSL.select(EMPLOYEE.EMPLOYEE_NUMBER).from(EMPLOYEE).where(EMPLOYEE.COMMISSION.isNull))
                        ).returningResult(SALE_COPY.EMPLOYEE_NUMBER)
                ).insertInto(EMPLOYEE_STATUS, EMPLOYEE_STATUS.EMPLOYEE_NUMBER, EMPLOYEE_STATUS.STATUS,
                    EMPLOYEE_STATUS.ACQUIRED_DATE)
                .select(DSL.selectDistinct(DSL.field(DSL.name(cteColumn), Long::class.java), DSL.`val`("REGULAR"),
                    DSL.`val`(LocalDate.now())).from(cteTable))
                .execute()
        }
        //retrieve all
        context.transaction { transactional ->
            DSL.using(transactional).selectFrom(EMPLOYEE_STATUS)
                .fetch().forEach { logger.info("Result: $it") }
            DSL.using(transactional).truncate(SALE_COPY).execute()
            DSL.using(transactional).truncate(EMPLOYEE_STATUS).execute()
        }
    }

    override fun getSalePrice(productId: Long, fraction: Float): Float {
        return context.transactionResult { transactional ->
            val salePrice = SalePrice()
            salePrice.setListPrice(
                DSL.field(
                    DSL.select(PRODUCT.MSRP.coerce(Float::class.java))
                        .from(PRODUCT).where(PRODUCT.PRODUCT_ID.eq(productId))
                )
            )
            salePrice.setQuantity(
                DSL.field(
                    DSL.select(PRODUCT.QUANTITY_IN_STOCK).from(PRODUCT).where(PRODUCT.PRODUCT_ID.eq(productId))
                )
            )
            salePrice.setFractionOfPrice(fraction)
            salePrice.execute(DSL.using(transactional).configuration())
            salePrice
        }?.returnValue ?: Float.NaN
    }

    override fun getId(instance: Sale): Long? = instance.saleId
}