package org.packt.jooq.model.office

import jakarta.persistence.Column

data class SalaryByOffice(
    @Column(name = "office_code") val code: String,
    @Column(name = "city") val city: String,
    @Column(name = "country") val country: String,
    @Column(name = "first_name") val firstName: String,
    @Column(name = "last_name") val lastName: String,
    @Column(name = "salary") val salary: Int,
    @Column(name = "next_salary") val nextSalary: Int
)