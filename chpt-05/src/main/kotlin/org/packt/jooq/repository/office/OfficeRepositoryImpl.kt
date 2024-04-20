package org.packt.jooq.repository.office

import org.jooq.DSLContext
import org.jooq.impl.DAOImpl
import org.jooq.impl.DSL
import org.packt.jooq.model.office.OfficeEntity
import org.packt.jooq.model.schema.tables.pojos.Office
import org.packt.jooq.model.schema.tables.records.OfficeRecord
import org.packt.jooq.model.schema.tables.references.CUSTOMERDETAIL
import org.packt.jooq.model.schema.tables.references.OFFICE
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional

@Transactional(readOnly = true)
@Repository
class OfficeRepositoryImpl(private val context: DSLContext) :
        DAOImpl<OfficeRecord, Office, String>(OFFICE, Office::class.java, context.configuration()),
        OfficeRepository {
    override fun findOfficesInTerritory(territory: String): MutableList<OfficeEntity> {
        return context.selectFrom(OFFICE)
                .where(org.packt.jooq.model.schema.tables.Office.OFFICE.TERRITORY.equal(territory))
                .fetchInto(OfficeEntity::class.java);
    }

    override fun findAllOfficeEntities(): List<OfficeEntity> {
        return context.selectFrom(OFFICE)
                .fetchInto(OfficeEntity::class.java);
    }

    override fun getOfficeWithCity(): List<Office> {
        return context.select(DSL.nvl(OFFICE.CITY, "N/A").`as`(OFFICE.CITY), OFFICE.asterisk().except(OFFICE.CITY))
                .from(OFFICE)
                .fetchInto(Office::class.java)
    }

    override fun getOfficesMatchingPattern(pattern: String): List<Office> {
        return context.selectFrom(OFFICE)
                .where(OFFICE.OFFICE_CODE.`in`(DSL.select(OFFICE.OFFICE_CODE)
                        .from(OFFICE)
                        .where(OFFICE.CITY.like("${pattern}%"))))
                .fetchInto(Office::class.java)
    }

    override fun getDistinctOffices(): List<Office> {
        return context.select()
                .from(OFFICE)
                .join(CUSTOMERDETAIL)
                .on(OFFICE.POSTAL_CODE.eq(CUSTOMERDETAIL.POSTAL_CODE))
                .where(DSL.row(OFFICE.CITY, OFFICE.COUNTRY).isDistinctFrom(CUSTOMERDETAIL.CITY, CUSTOMERDETAIL.COUNTRY))
                .fetchInto(Office::class.java)
    }

    override fun getId(instance: Office?): String? = instance?.officeCode
}