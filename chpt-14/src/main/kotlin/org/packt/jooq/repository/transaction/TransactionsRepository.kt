package org.packt.jooq.repository.transaction

import org.packt.jooq.model.schema.tables.pojos.BankTransaction
import java.math.BigDecimal

interface TransactionsRepository {
    fun groupTransactionsByCustomerNumber(): Map<Long?, List<BigDecimal?>>
    fun groupTransactionsByCustomerNumber2(): Map<Long?, List<BankTransaction?>>
}