package org.packt.jooq.model.office

import java.io.Serializable

class OfficeEntity(
        var officeCode: String?,
        var addressLineFirst: String?,
        var addressLineSecond: String?,
        var city: String?,
        var country: String?,
        var phone: String?,
        var postalCode: String?,
        var state: String?,
        var territory: String?,
        var internalBudget: Int?
) : Serializable {
    constructor() : this(null, null, null, null, null, null,
            null, null, null, null) {
    }
}