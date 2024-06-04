package org.packt.jooq.repository.transaction

import org.jooq.DSLContext
import org.jooq.Records.intoGroups
import org.jooq.impl.DAOImpl
import org.packt.jooq.model.schema.tables.pojos.BankTransaction
import org.packt.jooq.model.schema.tables.records.BankTransactionRecord
import org.packt.jooq.model.schema.tables.references.BANK_TRANSACTION
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal

@Repository
class TransactionsRepositoryImpl(private var context: DSLContext) :
        DAOImpl<BankTransactionRecord, BankTransaction, Long>(BANK_TRANSACTION, BankTransaction::class.java, context.configuration()),
        TransactionsRepository {
    private fun getTableReference() = BANK_TRANSACTION

    @Transactional(readOnly = true)
    override fun groupTransactionsByCustomerNumber(): Map<Long?, List<BigDecimal?>> {
        return context.select(BANK_TRANSACTION.CUSTOMER_NUMBER, BANK_TRANSACTION.TRANSFER_AMOUNT)
                .from(BANK_TRANSACTION)
                .fetchGroups(BANK_TRANSACTION.CUSTOMER_NUMBER, BANK_TRANSACTION.TRANSFER_AMOUNT)
    }

    @Transactional(readOnly = true)
    override fun groupTransactionsByCustomerNumber2(): Map<Long?, List<BankTransaction?>> {
        return context.select(BANK_TRANSACTION.CUSTOMER_NUMBER, BANK_TRANSACTION.TRANSFER_AMOUNT)
                .from(BANK_TRANSACTION)
                .collect(intoGroups({ it.getValue(BANK_TRANSACTION.CUSTOMER_NUMBER) }, { it.into(BankTransaction::class.java) }))
    }

    override fun getId(instance: BankTransaction?): Long? {
        return instance!!.transactionId
    }
}