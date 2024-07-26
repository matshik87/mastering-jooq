package org.packt.jooq.repository.extractions

interface ExtractionsRepository {
    fun extractProductsAsString(): String
    fun extractProductsAsString2(): String
    fun extractProductsAsJson(): String
    fun extractCsv(): String
    fun extractInserts(): String
}