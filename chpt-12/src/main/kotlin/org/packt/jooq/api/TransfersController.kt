package org.packt.jooq.api

import org.packt.jooq.model.schema.tables.pojos.BankTransaction
import org.packt.jooq.repository.transaction.TransactionsRepository
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.math.BigDecimal

@RestController
@RequestMapping("/transactions")
class TransfersController(val repository: TransactionsRepository) {
    @GetMapping("/byCustomer")
    fun groupByCustomerNumber(): ResponseEntity<Map<Long?, List<BigDecimal?>>> {
        return ResponseEntity.ok(repository.groupTransactionsByCustomerNumber())
    }

    @GetMapping("/byCustomer2")
    fun groupByCustomerNumber2(): ResponseEntity<Map<Long?, List<BankTransaction?>>> {
        return ResponseEntity.ok(repository.groupTransactionsByCustomerNumber2())
    }
}