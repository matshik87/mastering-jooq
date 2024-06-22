package org.packt.jooq.repository.manager

import org.jooq.DAO
import org.packt.jooq.model.managers.IndividualDetails
import org.packt.jooq.model.managers.ManagerDetails
import org.packt.jooq.model.schema.tables.pojos.Manager
import org.packt.jooq.model.schema.tables.records.ManagerRecord

interface ManagerRepository : DAO<ManagerRecord, Manager, Long> {
    fun getManagersWithOffices(): List<Manager>
    fun getManagersDetails(): List<ManagerDetails>
    fun getIndividuals(): List<IndividualDetails>
}