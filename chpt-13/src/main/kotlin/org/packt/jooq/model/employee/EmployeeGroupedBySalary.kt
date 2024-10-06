package org.packt.jooq.model.employee

import jakarta.persistence.Column


data class EmployeeGroup(val group: Any, val employees: List<EmployeeData>)
data class EmployeeData(
    @Column(name = "first_name") val firstName: String,
    @Column(name = "last_name") val lastName: String,
    @Column(name = "salary") val salary: Int
)