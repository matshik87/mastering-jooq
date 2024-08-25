package org.packt.jooq.repository.views

import org.jooq.DSLContext
import org.jooq.impl.DSL
import org.packt.jooq.model.schema.tables.references.CUSTOMER_MASTER
import org.packt.jooq.model.schema.tables.references.OFFICE_MASTER
import org.packt.jooq.model.views.CustomerWithOffice
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class ViewsRepositoryImpl(private val context: DSLContext) : ViewsRepository {
    private final val logger = LoggerFactory.getLogger(this::class.java)

    //assuming that country, city & state are enough for identity
    override fun getAllCustomersWithOffices(): List<CustomerWithOffice> {
        logger.info("Obtaining customers with offices 1")
        return context.transactionResult { transactional ->
            DSL.using(transactional).select(
                CUSTOMER_MASTER.CUSTOMER_NAME, CUSTOMER_MASTER.CREDIT_LIMIT,
                CUSTOMER_MASTER.CITY.`as`("customer_city"), OFFICE_MASTER.CITY.`as`("office_city"),
                OFFICE_MASTER.PHONE
            ).from(CUSTOMER_MASTER)
                .leftOuterJoin(OFFICE_MASTER)
                .on(
                    DSL.row(CUSTOMER_MASTER.COUNTRY, CUSTOMER_MASTER.STATE, CUSTOMER_MASTER.CITY)
                        .eq(OFFICE_MASTER.COUNTRY, OFFICE_MASTER.STATE, OFFICE_MASTER.CITY)
                ).orderBy(CUSTOMER_MASTER.CUSTOMER_NAME)
                .fetch()
        }.map { it.into(CustomerWithOffice::class.java) }
    }

    //it doesnt work, cause why not on free version
    //assuming that country, city & state are enough for identity
    override fun getAllCustomersWithOfficesUsingSynthKey(): List<CustomerWithOffice> {
        logger.info("Obtaining customers with offices using synthetic keys")
        return context.transactionResult { transactional ->
            DSL.using(transactional).select(
                CUSTOMER_MASTER.CUSTOMER_NAME, CUSTOMER_MASTER.CREDIT_LIMIT,
                CUSTOMER_MASTER.CITY.`as`("customer_city"), OFFICE_MASTER.CITY.`as`("office_city"),
                OFFICE_MASTER.PHONE
            ).from(CUSTOMER_MASTER)
                .leftOuterJoin(OFFICE_MASTER)
                .onKey()
                .orderBy(CUSTOMER_MASTER.CUSTOMER_NAME)
                .fetch()
        }.map { it.into(CustomerWithOffice::class.java) }
    }
}