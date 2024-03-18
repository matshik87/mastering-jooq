package org.packt.jooq.api

import org.jooq.Record
import org.jooq.Result
import org.packt.jooq.repository.CustomerDetailsRepository
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/customers/details")
class CustomerDetailsController(val repository: CustomerDetailsRepository) {
    @GetMapping
    fun getAllCustomerDetails(): ResponseEntity<Result<Record>> {
        return ResponseEntity.ok(repository.getAllDetails())
    }
}