package org.packt.jooq.model.office

import jakarta.persistence.Column

data class AddressDetails(
    @Column(name = "city") val cityName: String?,
    @Column(name = "phone") val mobileNumber: String?,
    @Column(name = "address_line_first") val addressFirstLine: String?,
    @Column(name = "address_line_second") val addressSecondLine: String?,
    @Column(name = "state") val stateName: String?,
    @Column(name = "country") val countryName: String?,
    @Column(name = "postal_code") val postBox: String?,
    @Column(name = "territory") val somePlace: String?
)
