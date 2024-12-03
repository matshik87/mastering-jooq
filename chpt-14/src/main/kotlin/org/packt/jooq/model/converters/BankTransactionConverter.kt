package org.packt.jooq.model.converters

import org.jooq.Converter
import org.packt.jooq.model.bank.transactions.TransactionStatus

class BankTransactionConverter : Converter<String, TransactionStatus> {
    override fun from(databaseObject: String?): TransactionStatus {
        return databaseObject?.let { TransactionStatus.valueOf(it) } ?: TransactionStatus.SUCCESS
    }

    override fun to(userObject: TransactionStatus?): String {
        return userObject?.toString() ?: TransactionStatus.SUCCESS.toString()
    }

    override fun fromType(): Class<String> = String::class.java

    override fun toType(): Class<TransactionStatus> = TransactionStatus::class.java
}