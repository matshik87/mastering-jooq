package org.packt.jooq.repository.customer

import org.jooq.DSLContext
import org.jooq.impl.DAOImpl
import org.packt.jooq.model.schema.tables.pojos.Customerdetail
import org.packt.jooq.model.schema.tables.records.CustomerdetailRecord
import org.packt.jooq.model.schema.tables.references.CUSTOMERDETAIL
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional

@Transactional(readOnly = true)
@Repository
class CustomerDetailsRepositoryImpl(private val context: DSLContext) :
        DAOImpl<CustomerdetailRecord, Customerdetail, Long>(CUSTOMERDETAIL, Customerdetail::class.java, context.configuration()),
        CustomerDetailsRepository {
    override fun getId(instance: Customerdetail?): Long? = instance?.customerNumber
}