package org.packt.jooq.repository.transaction.bank

import org.packt.jooq.model.bank.transactions.AverageTransactionForCardType
import org.packt.jooq.model.bank.transactions.CardType
import org.packt.jooq.model.bank.transactions.TransactionBalance
import org.packt.jooq.model.bank.transactions.TransactionStatus
import java.time.Month
import java.time.Year

interface BankTransactionRepository {
    fun getCumulativeBalances(status: TransactionStatus): List<TransactionBalance>
    fun getTransactionsWithRunningAverageByCardAndDate(month: Month, year: Year, cardType: CardType): List<AverageTransactionForCardType>
}