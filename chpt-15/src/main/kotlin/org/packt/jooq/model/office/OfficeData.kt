package org.packt.jooq.model.office

import jakarta.persistence.Column

data class OfficeData(@Column(name = "office_code") val code: String?,
    val details: AddressDetails?)
