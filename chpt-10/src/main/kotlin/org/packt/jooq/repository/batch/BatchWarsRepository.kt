package org.packt.jooq.repository.batch

import org.packt.jooq.model.batch.BatchWar

interface BatchWarsRepository {
    fun retrievingAll(): List<BatchWar>
    fun insertAll()
    fun updateAll()
}