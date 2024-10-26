package org.packt.jooq.repository.transaction.bank

import org.packt.jooq.model.bank.transactions.TransactionBalance
import org.packt.jooq.model.bank.transactions.TransactionStatus

interface BankTransactionRepository {
    fun getCumulativeBalances(status: TransactionStatus): List<TransactionBalance>
}