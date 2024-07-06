package org.packt.jooq.model.converters

import org.jooq.Converter
import org.packt.jooq.model.sale.VatTypes

class VatTypesConverter : Converter<String, VatTypes> {
    override fun from(databaseObject: String?): VatTypes? {
        return databaseObject?.let { instance ->
            VatTypes.entries.firstOrNull { it.name == instance }
        }
    }

    override fun to(userObject: VatTypes?): String? {
        return userObject?.name
    }

    override fun fromType(): Class<String> {
        return String::class.java
    }

    override fun toType(): Class<VatTypes> {
        return VatTypes::class.java
    }
}