package org.packt.jooq.repository.sales

import org.jooq.DSLContext
import org.jooq.impl.DAOImpl
import org.packt.jooq.model.schema.tables.pojos.Sale
import org.packt.jooq.model.schema.tables.records.SaleRecord
import org.packt.jooq.model.schema.tables.references.SALE
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional

@Repository
@Transactional(readOnly = true)
class SalesRepositoryImpl(private val context: DSLContext) :
        DAOImpl<SaleRecord, Sale, Long>(SALE, Sale::class.java, context.configuration()), SalesRespository {
    override fun findSaleByFiscalYear(year: Int): List<Sale> {
        return context.selectFrom(SALE)
                .where(SALE.FISCAL_YEAR.equal(year))
                .fetchInto(Sale::class.java)
    }

    override fun findSaleAscGtLimit(limit: Double): List<Sale> {
        return context.selectFrom(SALE)
                .where(SALE.SALE_.gt(limit))
                .orderBy(SALE.SALE_.asc())
                .fetchInto(Sale::class.java)
    }

    override fun getId(instance: Sale): Long? = instance.saleId
}