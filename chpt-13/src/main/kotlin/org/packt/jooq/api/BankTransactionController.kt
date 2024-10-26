package org.packt.jooq.api

import org.packt.jooq.model.bank.transactions.TransactionBalance
import org.packt.jooq.model.bank.transactions.TransactionStatus
import org.packt.jooq.repository.transaction.bank.BankTransactionRepository
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/bank-transactions")
class BankTransactionController(val repository: BankTransactionRepository) {
    @GetMapping("status/{status}")
    fun getCustomerBalancesByTransactionStatus(@PathVariable status: TransactionStatus): List<TransactionBalance> {
        return repository.getCumulativeBalances(status = status);
    }
}