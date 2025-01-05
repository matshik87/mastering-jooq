package org.packt.jooq.repository.batch

import org.jooq.DSLContext
import org.jooq.conf.Settings
import org.jooq.conf.StatementType
import org.jooq.impl.DSL
import org.packt.jooq.model.batch.BatchWar
import org.packt.jooq.model.schema.tables.references.BATCH_WARS
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Repository
import java.time.LocalDateTime

@Repository
class BatchWarsRepositoryImpl(private val context: DSLContext) : BatchWarsRepository {
    companion object {
        private val KeyPattern = "Value%s"
        private val InitialVersion = 0
    }

    private val logger = LoggerFactory.getLogger(this::class.java)

    override fun retrievingAll(): List<BatchWar> {
        logger.info("Retrieving all batch wars items")
        return context.transactionResult<List<BatchWar>?> { transactional ->
            DSL.using(transactional)
                .selectFrom(BATCH_WARS)
                .fetchSize(255)
                .fetchLazy()
                .fetchInto(BatchWar::class.java)
        }
    }

    override fun insertAll() {
        logger.info("Inserting all data")
        return context.transaction { transactional ->
            val newContext = DSL.using(
                transactional.derive(
                    Settings().withStatementType(StatementType.STATIC_STATEMENT).withBatchSize(15)
                )
            )
            val bindStatement = newContext.dsl().batch(
                newContext.insertInto(
                    BATCH_WARS,
                    BATCH_WARS.KEY,
                    BATCH_WARS.VALUE,
                    BATCH_WARS.VERSION
                )
                    .values(null as String?, null, null)
            )
            (0L until 100_000L).forEach {
                bindStatement.bind(KeyPattern.format(it), 0, InitialVersion)
            }
            logger.info("execute")
            bindStatement.execute()
            logger.info("All inserts were executed")
        }
    }

    override fun updateAll() {
        logger.info("Updating all records by update")
        return context.transaction { transactional ->
            val newContext = DSL.using(
                transactional.derive(
                    Settings().withStatementType(StatementType.STATIC_STATEMENT).withBatchSize(15)
                )
            )
            val bindUpdates = (430L..550L).map {
                newContext.update(BATCH_WARS)
                    .set(BATCH_WARS.VERSION, BATCH_WARS.VERSION.plus(1))
                    .set(BATCH_WARS.UPDATEDATE, LocalDateTime.now())
                    .where(BATCH_WARS.KEY.eq(KeyPattern.format(it)))
            }.toList()
            newContext.dsl().batch(bindUpdates).execute()
            logger.info("All update by insert was executed")
        }
    }
}