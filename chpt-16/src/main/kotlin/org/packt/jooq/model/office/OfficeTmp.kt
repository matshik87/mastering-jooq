package org.packt.jooq.model.office

import jakarta.persistence.Column

data class OfficeTmp(
    @Column(name = "office_code") val code: String,
    @Column(name = "country_sth") val country: String?
)
