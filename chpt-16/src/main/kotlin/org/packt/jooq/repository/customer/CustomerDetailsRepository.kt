package org.packt.jooq.repository.customer

import org.jooq.DAO
import org.packt.jooq.model.customer.CustomerFirst
import org.packt.jooq.model.customer.CustomerShort
import org.packt.jooq.model.customer.JpaCustomer
import org.packt.jooq.model.customer.PhoneToCreditLimit
import org.packt.jooq.model.schema.tables.pojos.Customer
import org.packt.jooq.model.schema.tables.pojos.Customerdetail
import org.packt.jooq.model.schema.tables.records.CustomerdetailRecord
import org.packt.jooq.model.various.CustomerData

interface CustomerDetailsRepository : DAO<CustomerdetailRecord, Customerdetail, Long> {
    fun getCustomerDetailsFromCities(): List<Customerdetail>
    fun getCustomerFistData(): List<CustomerFirst>
    fun createNew(customer: CustomerShort): Customer?
    fun getCustomerPhoneToCreditLimitMap(): List<PhoneToCreditLimit>
    fun getCustomerToCustomerDetailsMap(): Map<Customer, Customerdetail>
    fun getCustomerToCustomerDetailsMap2(): MutableMap<Long?, Customerdetail>
    fun getAll(): List<JpaCustomer>
    fun getDetailedCustomer(): List<CustomerData>
    fun iterateWithCursor(): Unit
}