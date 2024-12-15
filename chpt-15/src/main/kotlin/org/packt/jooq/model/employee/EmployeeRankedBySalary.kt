package org.packt.jooq.model.employee

import jakarta.persistence.Column

data class EmployeeRankedBySalary(
    @Column(name = "first_name") val name: String,
    @Column(name = "last_name") val surname: String,
    @Column(name = "salary") val salary: Int,
    @Column(name = "city") val officeCity: String,
    @Column(name = "country") val country: String,
    @Column(name = "office_code") val atOffice: String,
    @Column(name = "salary_rank") val rank: Int
)