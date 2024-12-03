package org.packt.jooq.model.converters

import org.jooq.Converter
import org.packt.jooq.model.bank.transactions.CardType
import org.packt.jooq.model.error.MissingRequiredValueException

class CardTypeConverter : Converter<String, CardType> {
    override fun from(databaseObject: String?): CardType = databaseObject?.let {
        CardType.valueOf(it)
    } ?: throw MissingRequiredValueException("Card Type was not provided")

    override fun to(userObject: CardType?): String {
        return userObject?.toString() ?: throw MissingRequiredValueException("Card Type was not provided")
    }

    override fun fromType(): Class<String> = String::class.java

    override fun toType(): Class<CardType> = CardType::class.java
}