package org.packt.jooq.repository.transaction

import java.math.BigDecimal

interface TransactionsRepository {
    fun groupTransactionsByCustomerNumber(): Map<Long?, List<BigDecimal?>>
}