package org.packt.jooq.model.sale

import jakarta.persistence.Column

data class OfficeRatio(
    @Column(name = "office_code") val office: String,
    @Column(name = "salaries") val totalSalary: Int,
    @Column(name = "ratio_to_report") val ratio: String
)