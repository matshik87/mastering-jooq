package org.packt.jooq.repository.sales

import org.packt.jooq.api.responses.NewSale
import org.packt.jooq.model.sale.*
import org.packt.jooq.model.schema.tables.pojos.Sale

interface SalesRepository {
    fun findSaleByFiscalYear(year: Int): List<Sale>
    fun findSaleAscGtLimit(limit: Double): List<Sale>
    fun findSalesForAverage(): List<Sale>
    fun findLargestSalesPerEmployees(): List<Sale>
    fun addSale(newSale: NewSale): Sale?
    fun getSalesBiggerThan(saleAmount: Double): List<Sale>
    fun retrieveById(id: Long): Unit
    fun updateSaleAmountForEmployee(employeeNumber: Long, fiscalYear: Int): Unit
    fun updateRateForYear(employeeNumber: Long, year: Int, rateType: RateTypes): Sale
    fun filterByFiscalYear(fiscalYear: Int): List<Sale>
    fun filterByTrend(trend: Trends): List<Sale>
    fun filterByMultipleConditions(saleConditions: SaleConditions): List<Sale>
    fun meanSales(): List<NaughtyAnnualSales>
    fun salesRankedByFiscalYear(): List<RankedSalesByYear>
    fun denseRankBySales(): List<DenseAnnualSales>
    fun topSales(): List<QualifiedSales>
    fun getGrowth(fiscalYear: Int): List<MomSaleResult>
    fun ratioReport(): List<SaleAnnualRatio>
    fun salaryRatioByOffices(): List<OfficeRatio>
    fun cet1(): Unit
    fun cetWithTable(): Unit
    fun cteAsInsert(): Unit
    fun getResultFromCte(): Unit
    fun updateSalesByEmployee(): Unit
    fun getSalePrice(productId: Long, fraction: Float): Float
}