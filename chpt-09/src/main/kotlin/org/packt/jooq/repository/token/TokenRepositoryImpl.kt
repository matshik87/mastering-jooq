package org.packt.jooq.repository.token

import org.jooq.DSLContext
import org.jooq.impl.DAOImpl
import org.packt.jooq.model.schema.tables.pojos.Token
import org.packt.jooq.model.schema.tables.records.TokenRecord
import org.packt.jooq.model.schema.tables.references.TOKEN
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional

@Transactional(readOnly = true)
@Repository
class TokenRepositoryImpl(private val context: DSLContext) :
    DAOImpl<TokenRecord, Token, Long>(TOKEN, Token::class.java, context.configuration()),
    TokenRepository {
    private val logger: Logger = LoggerFactory.getLogger(this::class.java)

    override fun getAllTokens(): List<Token> {
        return context.selectFrom(TOKEN)
            .fetchInto(Token::class.java)
    }

    override fun getId(instance: Token?): Long? = instance?.tokenId
}