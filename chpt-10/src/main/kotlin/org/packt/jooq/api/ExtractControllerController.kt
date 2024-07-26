package org.packt.jooq.api

import org.packt.jooq.repository.extractions.ExtractionsRepository
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/extract")
class ExtractControllerController(val repository: ExtractionsRepository) {
    @GetMapping("/string")
    fun groupByCustomerNumber(): String {
        return repository.extractProductsAsString()
    }

    @GetMapping("/string2")
    fun groupByCustomerNumber2(): String {
        return repository.extractProductsAsString2()
    }
}