package org.packt.jooq.api

import org.packt.jooq.model.bank.transactions.AverageTransactionForCardType
import org.packt.jooq.model.bank.transactions.CardType
import org.packt.jooq.model.bank.transactions.TransactionBalance
import org.packt.jooq.model.bank.transactions.TransactionStatus
import org.packt.jooq.repository.transaction.bank.BankTransactionRepository
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.time.Month
import java.time.Year

@RestController
@RequestMapping("/bank-transactions")
class BankTransactionController(val repository: BankTransactionRepository) {
    @GetMapping("status/{status}")
    fun getCustomerBalancesByTransactionStatus(@PathVariable status: TransactionStatus): List<TransactionBalance> {
        return repository.getCumulativeBalances(status = status);
    }

    @GetMapping("month/{month}/year/{year}/{cardType}")
    fun getAverageRunningSumsForCardType(
        @PathVariable month: Int,
        @PathVariable year: Int,
        @PathVariable cardType: CardType
    ): List<AverageTransactionForCardType> {
        val monthValue = Month.of(month)
        val yearValue = Year.of(year)
        return repository.getTransactionsWithRunningAverageByCardAndDate(monthValue, yearValue, cardType)
    }
}