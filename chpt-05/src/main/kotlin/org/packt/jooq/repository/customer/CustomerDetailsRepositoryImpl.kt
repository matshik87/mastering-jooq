package org.packt.jooq.repository.customer

import org.jooq.DSLContext
import org.jooq.impl.DAOImpl
import org.jooq.impl.DSL
import org.packt.jooq.model.schema.tables.pojos.Customerdetail
import org.packt.jooq.model.schema.tables.records.CustomerdetailRecord
import org.packt.jooq.model.schema.tables.references.CUSTOMERDETAIL
import org.packt.jooq.model.schema.tables.references.OFFICE
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional

@Transactional(readOnly = true)
@Repository
class CustomerDetailsRepositoryImpl(private val context: DSLContext) :
        DAOImpl<CustomerdetailRecord, Customerdetail, Long>(CUSTOMERDETAIL, Customerdetail::class.java, context.configuration()),
        CustomerDetailsRepository {

    override fun getCustomerDetailsFromCities(): List<Customerdetail> {
        return context.selectFrom(CUSTOMERDETAIL)
                .where(DSL.row(CUSTOMERDETAIL.CITY, CUSTOMERDETAIL.COUNTRY)
                        .`in`(DSL.select(OFFICE.CITY, OFFICE.COUNTRY).from(OFFICE)))
                .fetchInto(Customerdetail::class.java)
    }

    override fun getId(instance: Customerdetail?): Long? = instance?.customerNumber
}