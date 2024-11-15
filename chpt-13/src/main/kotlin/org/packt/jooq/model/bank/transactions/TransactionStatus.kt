package org.packt.jooq.model.bank.transactions

enum class TransactionStatus {
    SUCCESS,
    FAILED,
    UNAUTHORIZED,
    RETRIED
}