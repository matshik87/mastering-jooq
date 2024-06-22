package org.packt.jooq.repository.manager

import org.jooq.DSLContext
import org.jooq.impl.DAOImpl
import org.jooq.impl.DSL
import org.jooq.impl.SQLDataType
import org.packt.jooq.model.managers.IndividualDetails
import org.packt.jooq.model.managers.ManagerDetails
import org.packt.jooq.model.schema.tables.pojos.Manager
import org.packt.jooq.model.schema.tables.records.ManagerRecord
import org.packt.jooq.model.schema.tables.references.MANAGER
import org.packt.jooq.model.schema.tables.references.OFFICE
import org.packt.jooq.model.schema.tables.references.OFFICE_HAS_MANAGER
import org.springframework.stereotype.Repository

@Repository
class ManagerRepositoryImpl(private val context: DSLContext) :
    DAOImpl<ManagerRecord, Manager, Long>(MANAGER, Manager::class.java, context.configuration()),
    ManagerRepository {

    override fun getManagersWithOffices(): List<Manager> {
        return context.select(MANAGER.asterisk())
            .from(MANAGER)
            .innerJoin(OFFICE_HAS_MANAGER)
            .on(MANAGER.MANAGER_ID.equal(OFFICE_HAS_MANAGER.MANAGERS_MANAGER_ID))
            .innerJoin(OFFICE)
            .on(OFFICE.OFFICE_CODE.equal(OFFICE_HAS_MANAGER.OFFICES_OFFICE_CODE))
            .fetchInto(Manager::class.java)
    }

    override fun getManagersDetails(): List<ManagerDetails> {
        return context.select(DSL.table("tmp").asterisk())
            .from(
                MANAGER, DSL.jsonTable(MANAGER.MANAGER_DETAIL, DSL.`val`("$.projects[*]"))
                    .column("id").forOrdinality()
                    .column("name", SQLDataType.VARCHAR)
                    .column("start", SQLDataType.DATE)
                    .column("end", SQLDataType.DATE)
                    .column("role", SQLDataType.VARCHAR)
                    .column("type", SQLDataType.VARCHAR)
                    .column("details", SQLDataType.VARCHAR).`as`("tmp")
            )
            .fetchInto(ManagerDetails::class.java)
    }

    override fun getIndividuals(): List<IndividualDetails> {
        return context.select(DSL.table("tmp").asterisk())
            .from(
                MANAGER, DSL.jsonTable(MANAGER.MANAGER_DETAIL, DSL.`val`("$"))
                    .column("id").forOrdinality()
                    .column("firstName", SQLDataType.VARCHAR)
                    .column("lastName", SQLDataType.VARCHAR)
                    .column("gender", SQLDataType.VARCHAR)
                    .column("dob", SQLDataType.DATE)
                    .column("email", SQLDataType.VARCHAR)
                    .column("age", SQLDataType.INTEGER).`as`("tmp")
            ).fetchInto(IndividualDetails::class.java)
    }

    override fun getId(instance: Manager?): Long? = instance?.managerId
}