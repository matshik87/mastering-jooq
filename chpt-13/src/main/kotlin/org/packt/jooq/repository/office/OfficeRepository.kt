package org.packt.jooq.repository.office

import org.jooq.DAO
import org.packt.jooq.model.office.OfficeData
import org.packt.jooq.model.office.OfficeEntity
import org.packt.jooq.model.office.OfficeTmp
import org.packt.jooq.model.office.UpdateOffice
import org.packt.jooq.model.schema.tables.pojos.Employee
import org.packt.jooq.model.schema.tables.pojos.Office
import org.packt.jooq.model.schema.tables.records.OfficeRecord

interface OfficeRepository : DAO<OfficeRecord, Office, String> {
    fun findOfficesInTerritory(territory: String): MutableList<OfficeEntity>
    fun findAllOfficeEntities(): List<OfficeEntity>
    fun getOfficeWithCity(): List<Office>
    fun getOfficesMatchingPattern(pattern: String): List<Office>
    fun getDistinctOffices(): List<Office>
    fun createOffice(newOffice: OfficeEntity): Office?
    fun updateCityAndCountry(updateOffice: UpdateOffice): Unit
    fun removeOffice(officeCode: String): Unit
    fun getAllOfficeDetails(): List<OfficeData>
    fun createNewOffice(newOffice: OfficeEntity): Office
    fun updateExistingOffice(newOffice: OfficeEntity): Office
    fun getOfficesByEmployeeDensity(min: Int, max: Int): Map<Office, List<Employee>>
    fun getOfficesByEmployeeDensityUsingQualifier(min: Int, max: Int): Map<Office, List<Employee>>
    fun funTriesWithOffice(): List<OfficeTmp>
}