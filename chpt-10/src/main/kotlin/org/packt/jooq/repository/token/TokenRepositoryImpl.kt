package org.packt.jooq.repository.token

import org.jooq.DSLContext
import org.jooq.impl.DAOImpl
import org.jooq.impl.DSL
import org.packt.jooq.model.schema.tables.pojos.Token
import org.packt.jooq.model.schema.tables.records.TokenRecord
import org.packt.jooq.model.schema.tables.references.SALE
import org.packt.jooq.model.schema.tables.references.TOKEN
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Repository

@Repository
class TokenRepositoryImpl(private val context: DSLContext) :
    DAOImpl<TokenRecord, Token, Long>(TOKEN, Token::class.java, context.configuration()),
    TokenRepository {
    private val logger: Logger = LoggerFactory.getLogger(this::class.java)

    override fun getAllTokens(): List<Token> {
        return context.transactionResult { config ->
            DSL.using(config).selectFrom(TOKEN)
                .fetchInto(Token::class.java)
        }
    }

    override fun shouldFail(): Unit {
        context.transaction { configuration ->
            DSL.using(configuration).delete(SALE)
                .where(SALE.SALE_ID.eq(1L)).execute()
            DSL.using(configuration).transaction { inner ->
                DSL.using(inner).insertInto(TOKEN)
                    .set(TOKEN.SALE_ID, 1L).set(TOKEN.AMOUNT, 1000.0)
                    .execute()
            }
        }
    }

    override fun getId(instance: Token?): Long? = instance?.tokenId
}