package org.packt.jooq.repository.sales

import org.packt.jooq.api.responses.NewSale
import org.packt.jooq.model.schema.tables.pojos.Sale

interface SalesRepository {
    fun findSaleByFiscalYear(year: Int): List<Sale>
    fun findSaleAscGtLimit(limit: Double): List<Sale>
    fun findSalesForAverage(): List<Sale>
    fun findLargestSalesPerEmployees(): List<Sale>
    fun addSale(newSale: NewSale): Sale?
    fun getSalesBiggerThan(saleAmount: Double): List<Sale>
    fun retrieveById(id: Long): Unit
}