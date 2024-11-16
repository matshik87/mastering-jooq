package org.packt.jooq.model.employee

import jakarta.persistence.Column

data class UncommissionedSalary(
    @Column(name = "first_name") val firstName: String,
    @Column(name = "last_name") val lastName: String,
    @Column(name = "salary") val salary: Int,
    @Column(name = "office_code") val office: Int,
    @Column(name = "city") val city: String,
    @Column(name = "country") val country: String,
    @Column(name = "uncommissioned") val cumulatedSalary: Int,
)