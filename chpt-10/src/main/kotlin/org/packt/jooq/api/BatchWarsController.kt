package org.packt.jooq.api

import org.packt.jooq.model.batch.BatchWar
import org.packt.jooq.repository.batch.BatchWarsRepository
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/batch")
class BatchWarsController(val repository: BatchWarsRepository) {
    @GetMapping
    fun retrievingAll(): List<BatchWar> {
        return repository.retrievingAll()
    }

    @PostMapping
    fun insertAll(): Unit {
        return repository.insertAll()
    }

    @PutMapping
    fun updateAll(): Unit {
        return repository.updateAll()
    }
}