package org.packt.jooq.api

import org.packt.jooq.api.responses.NewSale
import org.packt.jooq.model.sale.*
import org.packt.jooq.model.schema.tables.pojos.Sale
import org.packt.jooq.repository.sales.SalesRepository
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/sales")
class SalesController(val repository: SalesRepository) {
    @GetMapping("/year/{year}")
    fun getAllCustomersByOrderDate(@PathVariable year: Int): ResponseEntity<List<Sale>> {
        return ResponseEntity.ok(repository.findSaleByFiscalYear(year))
    }

    @GetMapping("/limit/{limit}")
    fun getProductNamesByCollation(@PathVariable limit: Double): ResponseEntity<List<Sale>> {
        return ResponseEntity.ok(repository.findSaleAscGtLimit(limit))
    }

    @GetMapping("/avg")
    fun getAvgSale(): ResponseEntity<List<Sale>> {
        return ResponseEntity.ok(repository.findSalesForAverage())
    }

    @GetMapping("/annual")
    fun getMaxPerYear(): ResponseEntity<List<Sale>> {
        return ResponseEntity.ok(repository.findLargestSalesPerEmployees())
    }

    @PostMapping
    fun addSale(@RequestBody newSale: NewSale): ResponseEntity<Sale?> {
        return ResponseEntity.ok(repository.addSale(newSale))
    }

    @GetMapping("/bigger/{value}")
    @ResponseStatus(HttpStatus.OK)
    fun getSalesBiggerThan(@PathVariable value: Double): List<Sale> {
        return repository.getSalesBiggerThan(value)
    }

    @GetMapping("/id/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun getById(@PathVariable id: Long): Unit {
        repository.retrieveById(id)
    }

    @PostMapping("/{employeeNumber}/year/{fiscalYear}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun updateSalesByEmployeeNumber(@PathVariable employeeNumber: Long, @PathVariable fiscalYear: Int): Unit {
        repository.updateSaleAmountForEmployee(employeeNumber, fiscalYear);
    }

    @PostMapping("/{employeeNumber}/year/{fiscalYear}/rate/{rate}")
    fun updateRateByEmployeeNumberAndYear(
        @PathVariable employeeNumber: Long,
        @PathVariable fiscalYear: Int,
        @PathVariable(required = false) rate: RateTypes
    ): Sale {
        return repository.updateRateForYear(employeeNumber, fiscalYear, rate);
    }

    @GetMapping("/filter/fiscalYear/{fiscalYear}")
    fun filterByFiscalYear(@PathVariable fiscalYear: Int): List<Sale> {
        return repository.filterByFiscalYear(fiscalYear)
    }

    @GetMapping("/filter/trend/{trend}")
    fun filterByTrend(@PathVariable trend: Trends): List<Sale> {
        return repository.filterByTrend(trend)
    }

    @PostMapping("/filter")
    fun filterByMultipleConditions(@RequestBody saleConditions: SaleConditions): List<Sale> {
        return repository.filterByMultipleConditions(saleConditions)
    }

    @GetMapping("/means")
    fun naughtyMeans(): List<NaughtyAnnualSales> = repository.meanSales()

    @GetMapping("/rankedSales")
    fun getRankedSales(): List<RankedSalesByYear> = repository.salesRankedByFiscalYear()

    @GetMapping("/denseRank")
    fun getDensedRanking(): List<DenseAnnualSales> = repository.denseRankBySales()

    @Deprecated("shit is a commercial feature")
    @GetMapping("/top25")
    fun getTopSales(): List<QualifiedSales> = repository.topSales()

    @GetMapping("/mom/{fiscalYear}")
    fun getMomByYear(@PathVariable fiscalYear: Int): List<MomSaleResult> = repository.getGrowth(fiscalYear)

    @GetMapping("/ratio")
    fun getSaleRatio() = repository.ratioReport()

    @GetMapping("/salaryByOffice")
    fun getSalaryByOffice(): List<OfficeRatio> = repository.salaryRatioByOffices()

    @GetMapping("cet")
    fun cet1(): Unit = repository.cet1()

    @GetMapping("cet2")
    fun cet2(): Unit = repository.cetWithTable()

    @GetMapping("cet3")
    fun cet3(): Unit = repository.cteAsInsert()

    @GetMapping("cet4")
    fun cet4(): Unit = repository.getResultFromCte()

    @GetMapping("cet5")
    fun cet5(): Unit = repository.updateSalesByEmployee()

    @GetMapping("fraction/{productId}/{fraction}")
    fun getPriceFraction(@PathVariable productId: Long, @PathVariable fraction: Float): Float? = repository.getSalePrice(productId, fraction)
}