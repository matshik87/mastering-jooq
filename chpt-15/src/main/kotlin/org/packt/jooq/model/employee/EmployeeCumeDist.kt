package org.packt.jooq.model.employee

import jakarta.persistence.Column

data class EmployeeCumeDist(
    @Column(name = "first_name") val firstName: String,
    @Column(name = "last_name") val lastName: String,
    @Column(name = "salary") val salary: Int,
    @Column(name = "cume_dist") val hasLessThan: Double
)