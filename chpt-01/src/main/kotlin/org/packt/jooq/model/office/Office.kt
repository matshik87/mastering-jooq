package org.packt.jooq.model.office

import java.io.Serializable

class Office(
        val officeCode: String?,
        val addressLineFirst: String?,
        val addressLineSecond: String?,
        val city: String?,
        val country: String?,
        val phone: String?,
        val postalCode: String?,
        val state: String?,
        val territory: String?
) : Serializable {
    constructor() : this(null, null, null, null, null, null,
            null, null, null) {
    }
}