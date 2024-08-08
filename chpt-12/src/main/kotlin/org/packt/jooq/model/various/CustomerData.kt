package org.packt.jooq.model.various

import jakarta.persistence.Column
import java.math.BigDecimal

data class CustomerData(
    @Column(name = "customer_name") val name: String?,
    @Column(name = "credit_limit") val limit: BigDecimal?,
    @Column(name = "payments") val payments: List<PaymentData>?,
    @Column(name = "customer_details") val details: List<CustomerDetailData>?
)