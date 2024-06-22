package org.packt.jooq.repository.customer

import org.jooq.DSLContext
import org.jooq.Functions.nullOnAnyNull
import org.jooq.Records.mapping
import org.jooq.impl.DAOImpl
import org.jooq.impl.DSL
import org.packt.jooq.model.converters.YearMonthConverter
import org.packt.jooq.model.customer.CustomerFirst
import org.packt.jooq.model.customer.CustomerShort
import org.packt.jooq.model.customer.JpaCustomer
import org.packt.jooq.model.customer.PhoneToCreditLimit
import org.packt.jooq.model.schema.tables.pojos.Customer
import org.packt.jooq.model.schema.tables.pojos.Customerdetail
import org.packt.jooq.model.schema.tables.records.CustomerdetailRecord
import org.packt.jooq.model.schema.tables.references.CUSTOMER
import org.packt.jooq.model.schema.tables.references.CUSTOMERDETAIL
import org.packt.jooq.model.schema.tables.references.OFFICE
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import java.time.YearMonth

@Repository
class CustomerDetailsRepositoryImpl(private val context: DSLContext, private val converter: YearMonthConverter) :
    DAOImpl<CustomerdetailRecord, Customerdetail, Long>(
        CUSTOMERDETAIL,
        Customerdetail::class.java,
        context.configuration()
    ),
    CustomerDetailsRepository {

    @Transactional(readOnly = true)
    override fun getCustomerDetailsFromCities(): List<Customerdetail> {
        return context.selectFrom(CUSTOMERDETAIL)
            .where(
                DSL.row(CUSTOMERDETAIL.CITY, CUSTOMERDETAIL.COUNTRY)
                    .`in`(DSL.select(OFFICE.CITY, OFFICE.COUNTRY).from(OFFICE))
            )
            .fetchInto(Customerdetail::class.java)
    }

    @Transactional(readOnly = true)
    override fun getCustomerFistData(): List<CustomerFirst> {
        return context.select(
            CUSTOMER.CUSTOMER_NUMBER,
            CUSTOMER.CUSTOMER_NAME,
            CUSTOMER.FIRST_BUY_DATE.convertFrom { converter.from(it) })
            .from(CUSTOMER)
            .fetch { CustomerFirst(it.value1(), it.value2(), it.value3()) }
    }

    @Transactional
    override fun createNew(customer: CustomerShort): Customer? {
        return context.insertInto(CUSTOMER)
            .columns(CUSTOMER.CUSTOMER_NAME,
                CUSTOMER.CUSTOMER_NAME,
                CUSTOMER.CONTACT_FIRST_NAME,
                CUSTOMER.CONTACT_LAST_NAME,
                CUSTOMER.PHONE,
                CUSTOMER.FIRST_BUY_DATE.convertTo(YearMonth::class.java) { converter.to(it) })
            .values(
                customer.customerName, customer.customerName, customer.contactFirstName,
                customer.contactFirstName, customer.phone, customer.firstBuyDate
            )
            .returning()
            .fetchOneInto(Customer::class.java)
    }

    @Transactional(readOnly = true)
    override fun getCustomerPhoneToCreditLimitMap(): List<PhoneToCreditLimit> {
        return context.select(CUSTOMER.PHONE, CUSTOMER.CREDIT_LIMIT)
            .from(CUSTOMER)
            .fetch(mapping(nullOnAnyNull(::PhoneToCreditLimit)))
    }

    @Transactional(readOnly = true)
    override fun getCustomerToCustomerDetailsMap(): Map<Customer, Customerdetail> {
        return context.select()
            .from(CUSTOMER)
            .leftJoin(CUSTOMERDETAIL)
            .on(CUSTOMER.CUSTOMER_NUMBER.eq(CUSTOMERDETAIL.CUSTOMER_NUMBER))
            .fetchMap(Customer::class.java, Customerdetail::class.java)
    }

    @Transactional(readOnly = true)
    override fun getCustomerToCustomerDetailsMap2(): MutableMap<Long?, Customerdetail> {
        return context.select()
            .from(CUSTOMER)
            .leftJoin(CUSTOMERDETAIL)
            .on(CUSTOMER.CUSTOMER_NUMBER.eq(CUSTOMERDETAIL.CUSTOMER_NUMBER))
            .fetchMap(CUSTOMER.CUSTOMER_NUMBER) { it.into(Customerdetail::class.java) }
    }

    @Transactional(readOnly = true)
    override fun getAll(): List<JpaCustomer> {
        return context.select(
            CUSTOMER.CUSTOMER_NUMBER,
            CUSTOMER.CUSTOMER_NAME,
            CUSTOMER.CONTACT_FIRST_NAME,
            CUSTOMER.CONTACT_LAST_NAME,
            CUSTOMER.PHONE,
            CUSTOMER.FIRST_BUY_DATE.convertFrom { converter.from(it) },
            CUSTOMER.CREDIT_LIMIT
        )
            .from(CUSTOMER)
            .fetchInto(JpaCustomer::class.java)
    }

    override fun getId(instance: Customerdetail?): Long? = instance?.customerNumber
}