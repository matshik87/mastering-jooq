package org.packt.jooq.repository.token

import org.jooq.DAO
import org.packt.jooq.model.schema.tables.pojos.Token
import org.packt.jooq.model.schema.tables.records.TokenRecord

interface TokenRepository : DAO<TokenRecord, Token, Long> {
    fun getAllTokens(): List<Token>
    fun shouldFail()
}