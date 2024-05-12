package org.packt.jooq.repository.manager

import org.jooq.DSLContext
import org.jooq.impl.DAOImpl
import org.packt.jooq.model.schema.tables.pojos.Manager
import org.packt.jooq.model.schema.tables.records.ManagerRecord
import org.packt.jooq.model.schema.tables.references.MANAGER
import org.packt.jooq.model.schema.tables.references.OFFICE
import org.packt.jooq.model.schema.tables.references.OFFICE_HAS_MANAGER
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Repository

@Repository
class ManagerRepositoryImpl(private val context: DSLContext) :
        DAOImpl<ManagerRecord, Manager, Long>(MANAGER, Manager::class.java, context.configuration()),
        ManagerRepository {
    private val logger: Logger = LoggerFactory.getLogger(this::class.java)

    override fun getManagersWithOffices(): List<Manager> {
        return context.select(MANAGER.asterisk())
                .from(MANAGER)
                .innerJoin(OFFICE_HAS_MANAGER)
                .on(MANAGER.MANAGER_ID.equal(OFFICE_HAS_MANAGER.MANAGERS_MANAGER_ID))
                .innerJoin(OFFICE)
                .on(OFFICE.OFFICE_CODE.equal(OFFICE_HAS_MANAGER.OFFICES_OFFICE_CODE))
                .fetchInto(Manager::class.java)
    }

    override fun getId(instance: Manager?): Long? = instance?.managerId
}