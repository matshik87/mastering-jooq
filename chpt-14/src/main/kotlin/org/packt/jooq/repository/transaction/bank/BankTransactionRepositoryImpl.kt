package org.packt.jooq.repository.transaction.bank

import org.jooq.DSLContext
import org.jooq.impl.DSL
import org.packt.jooq.model.bank.transactions.AverageTransactionForCardType
import org.packt.jooq.model.bank.transactions.CardType
import org.packt.jooq.model.bank.transactions.TransactionBalance
import org.packt.jooq.model.bank.transactions.TransactionStatus
import org.packt.jooq.model.schema.tables.references.BANK_TRANSACTION
import org.springframework.stereotype.Repository
import java.time.LocalDateTime
import java.time.Month
import java.time.Year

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

    override fun getTransactionsWithRunningAverageByCardAndDate(
        month: Month,
        year: Year,
        cardType: CardType
    ): List<AverageTransactionForCardType> {
        val start = LocalDateTime.of(year.value, month, 1, 0, 0, 0)
        val end = start.plusMonths(1).withDayOfMonth(1).minusDays(1)
        return context.transactionResult { transactional ->
            DSL.using(transactional).select(
                BANK_TRANSACTION.CACHING_DATE, BANK_TRANSACTION.CARD_TYPE,
                DSL.sum(BANK_TRANSACTION.TRANSFER_AMOUNT).`as`("daily_sum"),
                DSL.avg(DSL.sum(BANK_TRANSACTION.TRANSFER_AMOUNT)).over().partitionBy(BANK_TRANSACTION.CARD_TYPE)
                    .orderBy(BANK_TRANSACTION.CACHING_DATE).rowsBetweenPreceding(2).andCurrentRow()
                    .`as`("transaction_running_avg")
            ).from(BANK_TRANSACTION)
                .where(BANK_TRANSACTION.CACHING_DATE.between(start, end).and(BANK_TRANSACTION.CARD_TYPE.eq(cardType)))
                .groupBy(BANK_TRANSACTION.CACHING_DATE, BANK_TRANSACTION.CARD_TYPE)
                .orderBy(BANK_TRANSACTION.CACHING_DATE)
                .fetch()
        }.into(AverageTransactionForCardType::class.java)
    }
}