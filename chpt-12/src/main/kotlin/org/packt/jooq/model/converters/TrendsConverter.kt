package org.packt.jooq.model.converters

import org.jooq.Converter
import org.packt.jooq.model.sale.Trends

class TrendsConverter : Converter<String, Trends> {
    override fun from(databaseObject: String?): Trends? {
        return databaseObject?.let { instance ->
            Trends.entries.firstOrNull { it.name == instance }
        }
    }

    override fun to(userObject: Trends?): String? {
        return userObject?.name
    }

    override fun fromType(): Class<String> {
        return String::class.java
    }

    override fun toType(): Class<Trends> {
        return Trends::class.java
    }
}