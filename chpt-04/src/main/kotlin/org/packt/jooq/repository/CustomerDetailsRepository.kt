package org.packt.jooq.repository

import org.jooq.DSLContext
import org.jooq.Record
import org.jooq.Result
import org.packt.jooq.model.schema.tables.references.CUSTOMER
import org.packt.jooq.model.schema.tables.references.CUSTOMERDETAIL
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional

@Transactional(readOnly = true)
@Repository
class CustomerDetailsRepository(private val context: DSLContext) {
    fun getAllDetails(): Result<Record> {
        return context.select().from(CUSTOMERDETAIL)
                .join(CUSTOMER)
                .on(CUSTOMERDETAIL.CUSTOMER_NUMBER.eq(CUSTOMER.CUSTOMER_NUMBER))
                .fetch()
    }
}