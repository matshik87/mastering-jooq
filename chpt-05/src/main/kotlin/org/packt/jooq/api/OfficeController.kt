package org.packt.jooq.api

import org.packt.jooq.model.office.OfficeEntity
import org.packt.jooq.repository.office.OfficeRepository
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/offices")
class OfficeController(val repository: OfficeRepository) {
    @GetMapping
    fun getAllOffices(): ResponseEntity<List<OfficeEntity>> {
        return ResponseEntity.ok(repository.findAllOfficeEntities());
    }

    @GetMapping(value = ["/{territory}"])
    fun getOfficeByTerritory(@PathVariable territory: String): ResponseEntity<List<OfficeEntity>> {
        return ResponseEntity.ok(repository.findOfficesInTerritory(territory));
    }
}