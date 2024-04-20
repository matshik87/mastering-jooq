package org.packt.jooq.api

import org.packt.jooq.model.office.OfficeEntity
import org.packt.jooq.model.schema.tables.pojos.Office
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

    @GetMapping(value = ["/territory/{territory}"])
    fun getOfficeByTerritory(@PathVariable territory: String): ResponseEntity<List<OfficeEntity>> {
        return ResponseEntity.ok(repository.findOfficesInTerritory(territory));
    }

    @GetMapping(value = ["/cities"])
    fun getOfficeWithCity(): ResponseEntity<List<Office>> {
        return ResponseEntity.ok(repository.getOfficeWithCity());
    }

    @GetMapping(value = ["/cities/{pattern}"])
    fun getOfficeWithCity(@PathVariable pattern: String): ResponseEntity<List<Office>> {
        return ResponseEntity.ok(repository.getOfficesMatchingPattern(pattern));
    }

    @GetMapping("/distinct")
    fun getDistinctOffices(): ResponseEntity<List<Office>> {
        return ResponseEntity.ok(repository.getDistinctOffices())
    }
}