package org.packt.jooq.api

import org.packt.jooq.api.responses.NewSale
import org.packt.jooq.model.schema.tables.pojos.Sale
import org.packt.jooq.repository.sales.SalesRespository
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/sales")
class SalesController(val repository: SalesRespository) {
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
}