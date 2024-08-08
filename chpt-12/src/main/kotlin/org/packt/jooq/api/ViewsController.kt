package org.packt.jooq.api

import org.packt.jooq.model.views.CustomerWithOffice
import org.packt.jooq.repository.views.ViewsRepository
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/views")
class ViewsController(val repository: ViewsRepository) {
    @ResponseStatus(HttpStatus.OK)
    @GetMapping("/all1")
    fun getAllCustomersWithOffices1(): List<CustomerWithOffice> {
        return repository.getAllCustomersWithOffices()
    }
}