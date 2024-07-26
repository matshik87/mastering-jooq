package org.packt.jooq.api

import org.packt.jooq.repository.extractions.ExtractionsRepository
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/extract")
class ExtractControllerController(val repository: ExtractionsRepository) {
    @GetMapping("/string")
    fun extractAsString(): String {
        return repository.extractProductsAsString()
    }

    @GetMapping("/string2")
    fun extractAsString2(): String {
        return repository.extractProductsAsString2()
    }

    @GetMapping("/json")
    fun extractAsJson(): String {
        return repository.extractProductsAsJson()
    }

    @GetMapping("/csv")
    fun extractCsv(): String {
        return repository.extractCsv()
    }

    @GetMapping("/inserts")
    fun extractInserts(): String {
        return repository.extractInserts()
    }
}