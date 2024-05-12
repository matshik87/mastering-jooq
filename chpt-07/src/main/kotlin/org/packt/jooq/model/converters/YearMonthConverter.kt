package org.packt.jooq.model.converters

import org.jooq.Converter
import org.springframework.stereotype.Component
import java.time.YearMonth
import java.time.temporal.ChronoField

@Component
class YearMonthConverter : Converter<Int, YearMonth> {
    override fun from(databaseObject: Int?): YearMonth? {
        return databaseObject?.let { YearMonth.of(1970, 1).with(ChronoField.PROLEPTIC_MONTH, it.toLong()) }
    }

    override fun to(userObject: YearMonth?): Int? {
        return userObject?.let { it.getLong(ChronoField.PROLEPTIC_MONTH).toInt() }
    }

    override fun fromType(): Class<Int> {
        return Int::class.java
    }

    override fun toType(): Class<YearMonth> {
        return YearMonth::class.java
    }
}