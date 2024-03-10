package org.packt.jooq.repository

import org.packt.jooq.model.office.Office
import org.jooq.DSLContext
import org.jooq.impl.DSL.field
import org.jooq.impl.DSL.table
import org.springframework.stereotype.Repository

@Repository
class OfficeRepository(val context: DSLContext) {
    fun findOfficesInTerritory(territory: String): MutableList<Office> {
        return context.selectFrom(table("office"))
                .where(field("territory").eq(territory))
                .fetchInto(Office::class.java);
    }

    fun findAll(): List<Office> {
        return context.select(table("office"))
                .fetchInto(Office::class.java);
    }
}