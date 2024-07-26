package org.packt.jooq.repository.sales

import org.jooq.DSLContext
import org.jooq.impl.DAOImpl
import org.jooq.impl.DSL
import org.packt.jooq.api.responses.NewSale
import org.packt.jooq.model.schema.tables.pojos.Sale
import org.packt.jooq.model.schema.tables.records.SaleRecord
import org.packt.jooq.model.schema.tables.references.SALE
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional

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

    override fun getId(instance: Sale): Long? = instance.saleId
}