package org.packt.jooq.repository

import org.packt.jooq.model.office.Office
import org.jooq.DSLContext
import org.jooq.impl.DSL.field
import org.jooq.impl.DSL.table
import org.packt.jooq.model.schema.tables.references.OFFICE
import org.springframework.stereotype.Repository

@Repository
class OfficeRepository(private val context: DSLContext) {
    fun findOfficesInTerritory(territory: String): MutableList<Office> {
        return context.selectFrom(OFFICE)
                .where(org.packt.jooq.model.schema.tables.Office.OFFICE.TERRITORY.equal(territory))
                .fetchInto(Office::class.java);
    }

    fun findAll(): List<Office> {
        return context.selectFrom(OFFICE)
                .fetchInto(Office::class.java);
    }
}