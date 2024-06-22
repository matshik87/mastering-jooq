package org.packt.jooq.api

import org.packt.jooq.model.managers.IndividualDetails
import org.packt.jooq.model.managers.ManagerDetails
import org.packt.jooq.repository.manager.ManagerRepository
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/managers")
class ManagersController(val repository: ManagerRepository) {
    @GetMapping("/details")
    fun getAllDetails(): ResponseEntity<List<ManagerDetails>> {
        return ResponseEntity.ok(repository.getManagersDetails())
    }

    @GetMapping("/individuals")
    fun getIndividuals(): ResponseEntity<List<IndividualDetails>> {
        return ResponseEntity.ok(repository.getIndividuals())
    }
}