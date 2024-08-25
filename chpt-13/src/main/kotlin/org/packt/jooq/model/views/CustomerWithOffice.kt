package org.packt.jooq.model.views

import jakarta.persistence.Column
import java.math.BigDecimal

data class CustomerWithOffice(
    @Column(name = "customer_name") val name: String?,
    @Column(name = "credit_limit") val creditLimit: BigDecimal?,
    @Column(name = "customer_city") val customerCity: String?,
    @Column(name = "office_city") val officeCity: String?,
    @Column(name = "phone") val phoneNumber: String?
)
