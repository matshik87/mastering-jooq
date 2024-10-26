package org.packt.jooq.repository.transaction.bank

import org.jooq.DSLContext
import org.jooq.impl.DSL
import org.packt.jooq.model.bank.transactions.TransactionBalance
import org.packt.jooq.model.bank.transactions.TransactionStatus
import org.packt.jooq.model.schema.tables.references.BANK_TRANSACTION
import org.springframework.stereotype.Repository

@Repository
class BankTransactionRepositoryImpl(private val context: DSLContext) : BankTransactionRepository {
    override fun getCumulativeBalances(status: TransactionStatus): List<TransactionBalance> {
        return context.transactionResult { transactional ->
            DSL.using(transactional).select(
                BANK_TRANSACTION.CUSTOMER_NUMBER,
                BANK_TRANSACTION.CACHING_DATE,
                BANK_TRANSACTION.TRANSFER_AMOUNT,
                BANK_TRANSACTION.STATUS,
                DSL.sum(BANK_TRANSACTION.TRANSFER_AMOUNT).over().partitionBy(BANK_TRANSACTION.CUSTOMER_NUMBER)
                    .orderBy(BANK_TRANSACTION.CACHING_DATE).rowsBetweenUnboundedPreceding().andCurrentRow()
                    .`as`("current_balance")
            ).from(BANK_TRANSACTION)
                .where(BANK_TRANSACTION.STATUS.eq(status))
                .fetch()
        }.into(TransactionBalance::class.java)
    }
}