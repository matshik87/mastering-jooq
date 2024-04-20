package org.packt.jooq.repository.office

import org.jooq.DAO
import org.packt.jooq.model.office.OfficeEntity
import org.packt.jooq.model.schema.tables.pojos.Office
import org.packt.jooq.model.schema.tables.records.OfficeRecord

interface OfficeRepository : DAO<OfficeRecord, Office, String> {
    fun findOfficesInTerritory(territory: String): MutableList<OfficeEntity>
    fun findAllOfficeEntities(): List<OfficeEntity>
    fun getOfficeWithCity(): List<Office>
    fun getOfficesMatchingPattern(pattern: String): List<Office>
    fun getDistinctOffices(): List<Office>
}