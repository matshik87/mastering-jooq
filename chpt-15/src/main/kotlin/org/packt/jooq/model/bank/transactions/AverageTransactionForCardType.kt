package org.packt.jooq.model.bank.transactions

import jakarta.persistence.Column
import java.math.BigDecimal
import java.time.LocalDateTime

data class AverageTransactionForCardType(
    @Column(name = "caching_date") val cachingDate: LocalDateTime,
    @Column(name = "card_type") val cardType: CardType,
    @Column(name = "daily_sum") val currentSum: BigDecimal,
    @Column(name = "transaction_running_avg") val currentAverageSum: BigDecimal
)