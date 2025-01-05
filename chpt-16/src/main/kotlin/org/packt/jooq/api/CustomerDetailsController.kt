package org.packt.jooq.api

import org.packt.jooq.model.customer.CustomerFirst
import org.packt.jooq.model.customer.CustomerShort
import org.packt.jooq.model.customer.JpaCustomer
import org.packt.jooq.model.customer.PhoneToCreditLimit
import org.packt.jooq.model.schema.tables.pojos.Customer
import org.packt.jooq.model.schema.tables.pojos.Customerdetail
import org.packt.jooq.model.various.CustomerData
import org.packt.jooq.repository.customer.CustomerDetailsRepository
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/customers")
class CustomerDetailsController(val repository: CustomerDetailsRepository) {
    @GetMapping("/details")
    fun getAllCustomerDetails(): ResponseEntity<List<Customerdetail>> {
        return ResponseEntity.ok(repository.findAll())
    }

    @GetMapping("/{id}")
    fun getById(@PathVariable id: Long): ResponseEntity<Customerdetail?> {
        return ResponseEntity.ok(repository.findById(id))
    }

    @GetMapping("/details/byOffice")
    fun getCustomerDetailsByOffice(): ResponseEntity<List<Customerdetail?>> {
        return ResponseEntity.ok(repository.getCustomerDetailsFromCities())
    }

    @GetMapping("/first")
    fun getFirst(): ResponseEntity<List<CustomerFirst>> {
        return ResponseEntity.ok(repository.getCustomerFistData())
    }

    @PostMapping
    fun createNew(@RequestBody request: CustomerShort): ResponseEntity<Customer> {
        return ResponseEntity.ok(repository.createNew(request))
    }

    @GetMapping("/map1")
    fun getCustomerMap(): ResponseEntity<List<PhoneToCreditLimit>> {
        return ResponseEntity.ok(repository.getCustomerPhoneToCreditLimitMap())
    }

    @GetMapping("/map2")
    fun getCustomerMap2(): ResponseEntity<Map<Customer, Customerdetail>> {
        return ResponseEntity.ok(repository.getCustomerToCustomerDetailsMap())
    }

    @GetMapping("/map3")
    fun getCustomerMap3(): ResponseEntity<Map<Long?, Customerdetail>> {
        return ResponseEntity.ok(repository.getCustomerToCustomerDetailsMap2())
    }

    @GetMapping("/all")
    fun getAll(): ResponseEntity<List<JpaCustomer>> {
        return ResponseEntity.ok(repository.getAll())
    }

    @GetMapping("/multiset")
    fun getMultiset(): ResponseEntity<List<CustomerData>> {
        return ResponseEntity.ok(repository.getDetailedCustomer())
    }

    @GetMapping("/cur")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun runCursor(): Unit {
        repository.iterateWithCursor()
    }

}