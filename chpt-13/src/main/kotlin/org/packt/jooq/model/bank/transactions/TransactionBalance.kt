package org.packt.jooq.model.bank.transactions

import jakarta.persistence.Column
import java.math.BigDecimal
import java.time.LocalDateTime

data class TransactionBalance(
    @Column(name = "customer_number") val customer: Long,
    @Column(name = "caching_date") val cachingDate: LocalDateTime,
    @Column(name = "transfer_amount") val transferAmount: BigDecimal,
    @Column(name = "status") val status: TransactionStatus,
    @Column(name = "current_balance") val currentBalance: BigDecimal
)
