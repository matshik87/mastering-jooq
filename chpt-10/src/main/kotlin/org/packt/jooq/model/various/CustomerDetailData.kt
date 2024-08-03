package org.packt.jooq.model.various

import jakarta.persistence.Column

data class CustomerDetailData(
    @Column(name = "city") val city: String?,
    @Column(name = "address_line_first") val addressFirstLine: String?,
    @Column(name = "state") val state: String?
)