package org.packt.jooq.model.customer

import jakarta.persistence.Column
import java.math.BigDecimal
import java.time.YearMonth

data class JpaCustomer(
    @Column(name = "customer_number") val number: Long?,
    @Column(name = "customer_name") val nickname: String,
    @Column(name = "contact_first_name") val firstName: String,
    @Column(name = "contact_last_name") val surname: String,
    @Column(name = "phone") val mobileNumber: String,
    @Column(name = "first_buy_date") val firstBoughtOn: YearMonth?,
    @Column(name = "credit_limit") val cardLimit: BigDecimal?
)
