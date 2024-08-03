package org.packt.jooq.model.converters

import org.jooq.Converter
import org.packt.jooq.model.sale.RateTypes

class RateTypesConverter : Converter<String, RateTypes> {
    override fun from(databaseObject: String?): RateTypes? {
        return databaseObject?.let { enumName -> RateTypes.entries.firstOrNull { it.name == enumName } }
    }

    override fun to(userObject: RateTypes?): String? {
        return userObject?.name
    }

    override fun fromType(): Class<String> {
        return String::class.java
    }

    override fun toType(): Class<RateTypes> {
        return RateTypes::class.java
    }
}